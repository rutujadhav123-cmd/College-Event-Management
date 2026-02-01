package com.igap.collegeevents.Admin;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.*;
import com.google.firebase.firestore.FirebaseFirestore;
import com.igap.collegeevents.ForgotPasswordActivity;
import com.igap.collegeevents.R;
import com.igap.collegeevents.Student.StudentDashboardActivity;

public class LoginActivity extends  AppCompatActivity {

    EditText etEmail, etPassword;
    Button btnLogin;
    TextView tvRegister,txtforgotPass;
    FirebaseAuth mAuth;
    FirebaseFirestore db;
    ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);
        txtforgotPass=findViewById(R.id.txtforgotPass);


        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        progressDialog = new ProgressDialog(this);
        progressDialog.setCancelable(false);
        progressDialog.setMessage("Logging in...");

        btnLogin.setOnClickListener(v -> loginUser());

        tvRegister.setOnClickListener(v ->
        {
            startActivity(new Intent(LoginActivity.this, ChooseRegistrationActivity.class));
        });

        txtforgotPass.setOnClickListener(v ->
        {
            startActivity(new Intent(LoginActivity.this, ForgotPasswordActivity.class));
        });
    }

    private void loginUser()
    {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty())
        {
            etEmail.setError("Enter Email");
            return;
        }
        if (password.isEmpty())
        {
            etPassword.setError("Enter Password");
            return;
        }

        progressDialog.show();

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task ->
                {
                    btnLogin.setEnabled(true);
                    if (task.isSuccessful())
                    {
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null)
                        {
                            checkUserRole(user.getUid());
                        }
                        else
                        {
                            progressDialog.dismiss();
                            Toast.makeText(LoginActivity.this, "Login failed: User is null", Toast.LENGTH_SHORT).show();
                        }
                    }
                    else
                    {
                        progressDialog.dismiss();
                        Toast.makeText(LoginActivity.this, "Login failed: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void checkUserRole(String uid)
    {
        db.collection("users").document(uid).get()
                .addOnSuccessListener(documentSnapshot ->
                {
                    progressDialog.dismiss();

                    if (documentSnapshot.exists())
                    {
                        String role = documentSnapshot.getString("role");

                        if (role.equalsIgnoreCase("admin"))
                        {
                            Toast.makeText(this, "Teacher Login Successfully", Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(LoginActivity.this, AdminDashboardActivity.class));
                        }
                        else if (role.equalsIgnoreCase("student"))
                        {
                            Toast.makeText(this, "Student Login Successfully", Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(LoginActivity.this, StudentDashboardActivity.class));
                        }
                        else
                        {
                            Toast.makeText(LoginActivity.this, "Invalid role found.", Toast.LENGTH_SHORT).show();
                        }

                        finish();
                    }
                    else
                    {
                        Toast.makeText(LoginActivity.this, "User profile not found.", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e ->
                {
                    progressDialog.dismiss();
                    Toast.makeText(LoginActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
