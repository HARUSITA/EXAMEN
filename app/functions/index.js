const { onCall, HttpsError } = require("firebase-functions/v2/https");
const admin = require("firebase-admin");

admin.initializeApp();

exports.sendNotification = onCall(async (request) => {
  if (!request.auth) {
    throw new HttpsError("unauthenticated", "Debes iniciar sesión.");
  }

  const senderUid = request.auth.uid;
  const title = request.data.title;
  const body = request.data.body;
  const sendToAll = request.data.sendToAll === true;
  const recipientIds = Array.isArray(request.data.recipientIds) ? request.data.recipientIds : [];

  if (!title || !body) {
    throw new HttpsError("invalid-argument", "El título y el cuerpo son obligatorios.");
  }

  const db = admin.firestore();

  const senderDoc = await db.collection("users").doc(senderUid).get();
  if (!senderDoc.exists || senderDoc.data().role !== "admin") {
    throw new HttpsError("permission-denied", "Solo el administrador puede enviar notificaciones.");
  }

  let usersSnapshot;

  if (sendToAll) {
    usersSnapshot = await db.collection("users").get();
  } else {
    if (recipientIds.length === 0) {
      throw new HttpsError("invalid-argument", "Selecciona al menos un destinatario.");
    }

    const docs = await Promise.all(
      recipientIds.map((uid) => db.collection("users").doc(uid).get())
    );

    usersSnapshot = {
      docs: docs.filter((doc) => doc.exists),
    };
  }

  const tokens = [];
  const recipients = [];

  usersSnapshot.docs.forEach((doc) => {
    const user = doc.data();
    if (user.fcmToken) {
      tokens.push(user.fcmToken);
      recipients.push({ uid: doc.id, email: user.email || "" });
    }
  });

  if (tokens.length === 0) {
    throw new HttpsError("failed-precondition", "No hay tokens FCM disponibles.");
  }

  const message = {
    notification: {
      title: title,
      body: body,
    },
    data: {
      title: title,
      body: body,
      senderUid: senderUid,
    },
    tokens: tokens,
  };

  const response = await admin.messaging().sendEachForMulticast(message);

  const batch = db.batch();
  const senderEmail = senderDoc.data().email || "Administrador";

  recipients.forEach((recipient) => {
    const notificationRef = db
      .collection("users")
      .doc(recipient.uid)
      .collection("notifications")
      .doc();

    batch.set(notificationRef, {
      title: title,
      body: body,
      senderUid: senderUid,
      senderEmail: senderEmail,
      createdAt: admin.firestore.FieldValue.serverTimestamp(),
      read: false,
    });
  });

  const sentRef = db.collection("sentNotifications").doc();
  batch.set(sentRef, {
    title: title,
    body: body,
    senderUid: senderUid,
    senderEmail: senderEmail,
    sendToAll: sendToAll,
    recipients: recipients,
    createdAt: admin.firestore.FieldValue.serverTimestamp(),
    successCount: response.successCount,
    failureCount: response.failureCount,
  });

  await batch.commit();

  return {
    ok: true,
    successCount: response.successCount,
    failureCount: response.failureCount,
  };
});
