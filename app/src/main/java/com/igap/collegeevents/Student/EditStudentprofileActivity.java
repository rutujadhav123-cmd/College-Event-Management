package com.igap.collegeevents.Student;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.igap.collegeevents.R;

import java.util.HashMap;
import java.util.Map;

public class EditStudentprofileActivity extends AppCompatActivity
{

    EditText etName, etEmail, etPassword;
    FirebaseAuth mAuth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_studentprofile);

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        loadUserData();
    }

    private void loadUserData()
    {
        String uid = mAuth.getCurrentUser().getUid();

        db.collection("users").document(uid).get()
                .addOnSuccessListener(documentSnapshot ->
                {
                    if (documentSnapshot.exists())
                    {
                        etName.setText(documentSnapshot.getString("fullName"));
                        etEmail.setText(documentSnapshot.getString("email"));
                    }
                });
    }

    public void updateUserData(View view)
    {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null)
        {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        String uid = user.getUid();
        String fullName = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (fullName.isEmpty() || email.isEmpty())
        {
            Toast.makeText(this, "Name and Email cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }


        Map<String, Object> params = new HashMap<>();

        params.put("fullName", fullName);
        params.put("email", email);

        db.collection("users").document(uid).update(params)
                .addOnSuccessListener(task ->
                {
                    Toast.makeText(this, "Profile updated", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e ->
                {
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });

        if (!password.isEmpty())
        {
            if (password.length() < 6)
            {
                etPassword.setError("Password must be at least 6 characters");
                return;
            }

            user.updatePassword(password)
                    .addOnSuccessListener(aVoid ->
                    {
                        Toast.makeText(this, "Password updated", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e ->
                    {
                        Toast.makeText(this, "Failed to update password: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        }
    }
}
