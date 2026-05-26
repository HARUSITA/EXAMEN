package com.escom.examenfirebasefcm;

import android.graphics.Color;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

public class UserListActivity extends AppCompatActivity {

    private LinearLayout containerUsers;
    private Button btnBack;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_list);

        db = FirebaseFirestore.getInstance();
        containerUsers = findViewById(R.id.containerUsers);
        btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());
        loadUsers();
    }

    private void loadUsers() {
        db.collection("users").orderBy("name").get()
                .addOnSuccessListener(querySnapshot -> {
                    if (querySnapshot.isEmpty()) {
                        addText("No hay usuarios registrados.");
                        return;
                    }

                    for (QueryDocumentSnapshot doc : querySnapshot) {
                        String name = doc.getString("name");
                        String email = doc.getString("email");
                        String phone = doc.getString("phone");
                        String role = doc.getString("role");

                        TextView item = new TextView(this);
                        item.setText("Nombre: " + name + "\nCorreo: " + email + "\nTeléfono: " + phone + "\nRol: " + role);
                        item.setTextSize(16);
                        item.setTextColor(Color.rgb(30, 30, 30));
                        item.setPadding(18, 18, 18, 18);

                        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.WRAP_CONTENT
                        );
                        params.setMargins(0, 0, 0, 14);
                        item.setLayoutParams(params);

                        containerUsers.addView(item);
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error al cargar usuarios: " + e.getMessage(), Toast.LENGTH_LONG).show()
                );
    }

    private void addText(String message) {
        TextView textView = new TextView(this);
        textView.setText(message);
        textView.setTextSize(16);
        textView.setPadding(0, 16, 0, 16);
        containerUsers.addView(textView);
    }
}
