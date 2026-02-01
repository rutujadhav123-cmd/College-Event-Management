package com.igap.collegeevents.Admin;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.igap.collegeevents.R;

import java.util.HashMap;

public class RegisterAsAdminActivity extends AppCompatActivity {

    EditText nameEditText, emailEditText, passwordEditText, mobileEditText;
    Button registerButton;

    FirebaseAuth mAuth;
    FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register_as_admin);

        mAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        nameEditText = findViewById(R.id.nameEditText);
        mobileEditText = findViewById(R.id.mobileEditText);
        emailEditText = findViewById(R.id.emailEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        registerButton = findViewById(R.id.registerButton);

        registerButton.setOnClickListener(v -> registerAdmin());
    }

    private void registerAdmin()
    {
        String fullName = nameEditText.getText().toString().trim();
        String mobile = mobileEditText.getText().toString().trim();
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();

        if (fullName.isEmpty())
        {
            nameEditText.setError("Enter full name");
            return;
        }

        if (mobile.isEmpty() || mobile.length() != 10)
        {
            mobileEditText.setError("Enter valid 10-digit mobile number");
            return;
        }

        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailEditText.setError("Enter valid email");
            return;
        }

        if (password.isEmpty() || password.length() < 8)
        {
            passwordEditText.setError("Password must be at least 8 characters");
            return;
        }

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(task ->
                {
                    String userId = mAuth.getCurrentUser().getUid();

                    HashMap<String, Object> adminMap = new HashMap<>();
                    adminMap.put("fullName", fullName);
                    adminMap.put("mobile", mobile);
                    adminMap.put("email", email);
                    adminMap.put("role", "admin");

                    firestore.collection("users").document(userId)
                            .set(adminMap)
                            .addOnSuccessListener(task1 ->
                            {
                                Toast.makeText(this, "Teacher registered successfully", Toast.LENGTH_SHORT).show();
                                startActivity(new Intent(RegisterAsAdminActivity.this, LoginActivity.class));
                                finish();
                            })
                            .addOnFailureListener(e ->
                                    Toast.makeText(this, " Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Authentication  Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}
