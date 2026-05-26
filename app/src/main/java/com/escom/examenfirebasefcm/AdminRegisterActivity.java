package com.escom.examenfirebasefcm;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.messaging.FirebaseMessaging;

import java.util.HashMap;
import java.util.Map;

public class AdminRegisterActivity extends AppCompatActivity {

    private static final String MASTER_PASSWORD = "ADMIN2026";

    private EditText edtMasterPassword, edtName, edtPhone, edtEmail, edtPassword;
    private Button btnRegisterAdmin;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_register);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        edtMasterPassword = findViewById(R.id.edtMasterPassword);
        edtName = findViewById(R.id.edtName);
        edtPhone = findViewById(R.id.edtPhone);
        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);
        btnRegisterAdmin = findViewById(R.id.btnRegisterAdmin);

        btnRegisterAdmin.setOnClickListener(v -> registerAdmin());
    }

    private void registerAdmin() {
        String masterPassword = edtMasterPassword.getText().toString().trim();
        String name = edtName.getText().toString().trim();
        String phone = edtPhone.getText().toString().trim();
        String email = edtEmail.getText().toString().trim();
        String password = edtPassword.getText().toString().trim();

        if (!MASTER_PASSWORD.equals(masterPassword)) {
            edtMasterPassword.setError("Contraseña maestra incorrecta");
            return;
        }

        if (name.isEmpty()) {
            edtName.setError("Ingresa tu nombre");
            return;
        }

        if (phone.isEmpty()) {
            edtPhone.setError("Ingresa tu teléfono");
            return;
        }

        if (email.isEmpty()) {
            edtEmail.setError("Ingresa tu correo");
            return;
        }

        if (password.length() < 6) {
            edtPassword.setError("La contraseña debe tener mínimo 6 caracteres");
            return;
        }

        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    String uid = auth.getCurrentUser().getUid();
                    saveAdminData(uid, name, phone, email);
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error al registrar administrador: " + e.getMessage(), Toast.LENGTH_LONG).show()
                );
    }

    private void saveAdminData(String uid, String name, String phone, String email) {
        FirebaseMessaging.getInstance().getToken()
                .addOnSuccessListener(token -> {
                    Map<String, Object> admin = new HashMap<>();
                    admin.put("uid", uid);
                    admin.put("name", name);
                    admin.put("phone", phone);
                    admin.put("email", email);
                    admin.put("role", "admin");
                    admin.put("fcmToken", token);
                    admin.put("createdAt", FieldValue.serverTimestamp());

                    db.collection("users").document(uid).set(admin)
                            .addOnSuccessListener(unused -> {
                                Toast.makeText(this, "Administrador registrado correctamente", Toast.LENGTH_SHORT).show();
                                startActivity(new Intent(AdminRegisterActivity.this, AdminHomeActivity.class));
                                finish();
                            })
                            .addOnFailureListener(e ->
                                    Toast.makeText(this, "Error al guardar administrador: " + e.getMessage(), Toast.LENGTH_LONG).show()
                            );
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error al obtener token FCM: " + e.getMessage(), Toast.LENGTH_LONG).show()
                );
    }
}
