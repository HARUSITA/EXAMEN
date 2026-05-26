package com.escom.examenfirebasefcm;

import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
public class SendNotificationActivity extends AppCompatActivity {

    private EditText edtTitle, edtBody;
    private CheckBox chkAllUsers;
    private LinearLayout containerRecipients;
    private Button btnSend, btnBack;

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    private final List<CheckBox> userCheckBoxes = new ArrayList<>();

    private String senderUid = "";
    private String senderEmail = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_send_notification);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        if (auth.getCurrentUser() != null) {
            senderUid = auth.getCurrentUser().getUid();
            senderEmail = auth.getCurrentUser().getEmail();
        }

        edtTitle = findViewById(R.id.edtTitle);
        edtBody = findViewById(R.id.edtBody);
        chkAllUsers = findViewById(R.id.chkAllUsers);
        containerRecipients = findViewById(R.id.containerRecipients);
        btnSend = findViewById(R.id.btnSend);
        btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());
        btnSend.setOnClickListener(v -> sendNotificationWithoutFunctions());

        loadRecipients();
    }

    private void loadRecipients() {
        db.collection("users").orderBy("name").get()
                .addOnSuccessListener(querySnapshot -> {
                    userCheckBoxes.clear();
                    containerRecipients.removeAllViews();

                    for (QueryDocumentSnapshot doc : querySnapshot) {
                        String uid = doc.getId();
                        String name = doc.getString("name");
                        String email = doc.getString("email");
                        String role = doc.getString("role");

                        CheckBox checkBox = new CheckBox(this);
                        checkBox.setText(name + " - " + email + " (" + role + ")");
                        checkBox.setTag(uid);
                        checkBox.setTextSize(15);
                        checkBox.setPadding(0, 8, 0, 8);

                        userCheckBoxes.add(checkBox);
                        containerRecipients.addView(checkBox);
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error al cargar destinatarios: " + e.getMessage(), Toast.LENGTH_LONG).show()
                );
    }

    private void sendNotificationWithoutFunctions() {
        String title = edtTitle.getText().toString().trim();
        String body = edtBody.getText().toString().trim();

        if (title.isEmpty()) {
            edtTitle.setError("Ingresa el título");
            return;
        }

        if (body.isEmpty()) {
            edtBody.setError("Ingresa el mensaje");
            return;
        }

        ArrayList<String> recipientIds = new ArrayList<>();

        if (chkAllUsers.isChecked()) {
            for (CheckBox checkBox : userCheckBoxes) {
                recipientIds.add(checkBox.getTag().toString());
            }
        } else {
            for (CheckBox checkBox : userCheckBoxes) {
                if (checkBox.isChecked()) {
                    recipientIds.add(checkBox.getTag().toString());
                }
            }
        }

        if (recipientIds.isEmpty()) {
            Toast.makeText(this, "Selecciona al menos un destinatario o marca enviar a todos", Toast.LENGTH_LONG).show();
            return;
        }

        btnSend.setEnabled(false);

        final int total = recipientIds.size();
        final int[] completed = {0};
        final int[] errors = {0};

        for (String recipientUid : recipientIds) {
            Map<String, Object> notification = new HashMap<>();
            notification.put("title", title);
            notification.put("body", body);
            notification.put("senderUid", senderUid);
            notification.put("senderEmail", senderEmail);
            notification.put("createdAt", FieldValue.serverTimestamp());
            notification.put("read", false);
            notification.put("deliveryType", "Firestore interno sin Cloud Functions");

            db.collection("users")
                    .document(recipientUid)
                    .collection("notifications")
                    .add(notification)
                    .addOnCompleteListener(task -> {
                        completed[0]++;

                        if (!task.isSuccessful()) {
                            errors[0]++;
                        }

                        if (completed[0] == total) {
                            saveSentNotification(title, body, recipientIds, errors[0]);
                        }
                    });
        }
    }

    private void saveSentNotification(String title, String body, ArrayList<String> recipientIds, int errors) {
        Map<String, Object> sent = new HashMap<>();
        sent.put("title", title);
        sent.put("body", body);
        sent.put("senderUid", senderUid);
        sent.put("senderEmail", senderEmail);
        sent.put("recipientIds", recipientIds);
        sent.put("totalRecipients", recipientIds.size());
        sent.put("createdAt", FieldValue.serverTimestamp());
        sent.put("deliveryType", "Firestore interno sin Cloud Functions");

        db.collection("sentNotifications")
                .add(sent)
                .addOnCompleteListener(task -> {
                    btnSend.setEnabled(true);

                    if (errors == 0) {
                        Toast.makeText(this, "Notificación guardada en historial", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Se guardó con " + errors + " errores", Toast.LENGTH_LONG).show();
                    }

                    edtTitle.setText("");
                    edtBody.setText("");
                    chkAllUsers.setChecked(false);

                    for (CheckBox checkBox : userCheckBoxes) {
                        checkBox.setChecked(false);
                    }
                });
    }
}