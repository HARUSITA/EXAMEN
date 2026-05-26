package com.escom.examenfirebasefcm;

import android.graphics.Color;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

public class NotificationHistoryActivity extends AppCompatActivity {

    private LinearLayout containerNotifications;
    private Button btnBack;
    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification_history);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        containerNotifications = findViewById(R.id.containerNotifications);
        btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());
        loadNotifications();
    }

    private void loadNotifications() {
        if (auth.getCurrentUser() == null) {
            finish();
            return;
        }

        String uid = auth.getCurrentUser().getUid();
        db.collection("users")
                .document(uid)
                .collection("notifications")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (querySnapshot.isEmpty()) {
                        addText("Aún no tienes notificaciones recibidas.");
                        return;
                    }

                    for (QueryDocumentSnapshot doc : querySnapshot) {
                        String title = doc.getString("title");
                        String body = doc.getString("body");
                        String senderEmail = doc.getString("senderEmail");

                        TextView item = new TextView(this);
                        item.setText("Título: " + title + "\nMensaje: " + body + "\nEnviado por: " + senderEmail);
                        item.setTextSize(16);
                        item.setTextColor(Color.rgb(30, 30, 30));
                        item.setPadding(18, 18, 18, 18);

                        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.WRAP_CONTENT
                        );
                        params.setMargins(0, 0, 0, 14);
                        item.setLayoutParams(params);

                        containerNotifications.addView(item);
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error al cargar historial: " + e.getMessage(), Toast.LENGTH_LONG).show()
                );
    }

    private void addText(String message) {
        TextView textView = new TextView(this);
        textView.setText(message);
        textView.setTextSize(16);
        textView.setPadding(0, 16, 0, 16);
        containerNotifications.addView(textView);
    }
}
