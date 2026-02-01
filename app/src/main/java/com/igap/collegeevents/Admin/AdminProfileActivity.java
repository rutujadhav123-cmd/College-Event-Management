package com.igap.collegeevents.Admin;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.igap.collegeevents.R;

public class AdminProfileActivity extends AppCompatActivity {

    TextView tvName, tvEmail, tvMobile;
    Button btnLogout, btnUpdateAdmin;

    FirebaseAuth mAuth;
    FirebaseFirestore db;

    String name, email, mobile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_profile);

        tvName = findViewById(R.id.etAdminName);
        tvEmail = findViewById(R.id.etAdminEmail);
        tvMobile = findViewById(R.id.etAdminMobile);
        btnLogout = findViewById(R.id.btnLogout);
        btnUpdateAdmin = findViewById(R.id.btnUpdateAdmin);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        String uid = mAuth.getCurrentUser().getUid();


        db.collection("users").document(uid).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        name = documentSnapshot.getString("fullName");
                        email = documentSnapshot.getString("email");
                        mobile = documentSnapshot.getString("mobile");

                        tvName.setText("Name: " + name);
                        tvEmail.setText("Email: " + email);
                        tvMobile.setText("Mobile: " + mobile);
                    } else {
                        Toast.makeText(this, "Admin profile not found", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });


        btnLogout.setOnClickListener(v ->
        {
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });

        btnUpdateAdmin.setOnClickListener(v ->
        {
            Intent intent = new Intent(AdminProfileActivity.this, EditAdminProfileActivity.class);
            intent.putExtra("name", name);
            intent.putExtra("email", email);
            intent.putExtra("mobile", mobile);
            startActivity(intent);
        });
    }
}
