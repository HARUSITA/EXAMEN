package com.escom.examenfirebasefcm;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class AdminHomeActivity extends AppCompatActivity {

    private Button btnProfile, btnHistory, btnUserList, btnSendNotification, btnLogout;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_home);

        auth = FirebaseAuth.getInstance();

        btnProfile = findViewById(R.id.btnProfile);
        btnHistory = findViewById(R.id.btnHistory);
        btnUserList = findViewById(R.id.btnUserList);
        btnSendNotification = findViewById(R.id.btnSendNotification);
        btnLogout = findViewById(R.id.btnLogout);

        btnProfile.setOnClickListener(v -> startActivity(new Intent(this, ProfileActivity.class)));
        btnHistory.setOnClickListener(v -> startActivity(new Intent(this, NotificationHistoryActivity.class)));
        btnUserList.setOnClickListener(v -> startActivity(new Intent(this, UserListActivity.class)));
        btnSendNotification.setOnClickListener(v -> startActivity(new Intent(this, SendNotificationActivity.class)));

        btnLogout.setOnClickListener(v -> {
            auth.signOut();
            startActivity(new Intent(AdminHomeActivity.this, MainActivity.class));
            finish();
        });
    }
}
