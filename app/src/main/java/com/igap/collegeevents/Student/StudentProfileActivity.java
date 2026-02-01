package com.igap.collegeevents.Student;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.igap.collegeevents.Admin.LoginActivity;
import com.igap.collegeevents.R;

public class StudentProfileActivity extends AppCompatActivity
{
    TextView tvName, tvEmail, tvRole;
    FirebaseAuth mAuth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_profile);

        tvName = findViewById(R.id.tvName);
        tvEmail = findViewById(R.id.tvEmail);
        tvRole = findViewById(R.id.tvRole);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        loadStudentProfile();
    }
    private void loadStudentProfile()
    {
        String uid = mAuth.getCurrentUser().getUid();

        db.collection("users").document(uid).get()
                .addOnSuccessListener(documentSnapshot ->
                {
                    if (documentSnapshot.exists())
                    {
                        tvName.setText("Name: " + documentSnapshot.getString("fullName"));
                        tvEmail.setText("Email: " + documentSnapshot.getString("email"));
                        tvRole.setText("Role: " + documentSnapshot.getString("role"));
                    }
                    else
                    {
                        Toast.makeText(this, " Your Profile not found", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e ->
                {
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
    public void logoutStudent(View view)
    {
        mAuth.signOut();
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }

    public void updateProfile(View view)
    {
        startActivity(new Intent(this, EditStudentprofileActivity.class));
    }
}
