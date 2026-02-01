package com.igap.collegeevents.Admin;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.igap.collegeevents.R;

import java.util.HashMap;

public class RegisterActivity extends AppCompatActivity
{

    EditText nameEditText, emailEditText, passwordEditText;
    Spinner roleSpinner;
    Button registerButton;

    FirebaseAuth mAuth;
    FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        mAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();


        nameEditText = findViewById(R.id.nameEditText);
        emailEditText = findViewById(R.id.emailEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        roleSpinner = findViewById(R.id.roleSpinner);
        registerButton = findViewById(R.id.registerButton);


        String[] roles = {"student", "admin"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, roles);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        roleSpinner.setAdapter(adapter);

        registerButton.setOnClickListener(view -> registerUser());
    }

    private void registerUser()
    {
        String fullName = nameEditText.getText().toString().trim();
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();
        String role = roleSpinner.getSelectedItem().toString();

        if (TextUtils.isEmpty(fullName))
        {
            nameEditText.setError("Enter full name");
            return;
        }

        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches())
        {
            emailEditText.setError("Enter valid email");
            return;
        }

        if (TextUtils.isEmpty(password) || password.length() < 8)
        {
            passwordEditText.setError("Password must be 8+ characters");
            return;
        }


        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(task->
                {
                    String userId = mAuth.getCurrentUser().getUid();


                    HashMap<String, Object> userMap = new HashMap<>();
                    userMap.put("fullName", fullName);
                    userMap.put("email", email);
                    userMap.put("role", role);

                    firestore.collection("users").document(userId)
                            .set(userMap)
                            .addOnSuccessListener(task1 ->
                            {
                                Toast.makeText(this, "Registration successfully", Toast.LENGTH_SHORT).show();
                                startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
                                finish();
                            })
                            .addOnFailureListener(e ->
                            {
                                Toast.makeText(this, "Error saving user: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            });

                })
                .addOnFailureListener(e ->
                {
                    Toast.makeText(this, "Registration failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
