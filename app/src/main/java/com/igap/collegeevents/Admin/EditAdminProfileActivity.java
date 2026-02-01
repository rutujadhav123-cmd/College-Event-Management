package com.igap.collegeevents.Admin;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.igap.collegeevents.R;

import java.util.HashMap;
import java.util.Map;

public class EditAdminProfileActivity extends AppCompatActivity {

    EditText etName, etEmail, etPhone;
    Button btnUpdate;

    FirebaseFirestore db;
    FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_admin_profile);

        etName = findViewById(R.id.etAdminName);
        etEmail = findViewById(R.id.etAdminEmail);
        etPhone = findViewById(R.id.etAdminPhone);
        btnUpdate = findViewById(R.id.btnUpdateAdmin);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        String name = getIntent().getStringExtra("name");
        String email = getIntent().getStringExtra("email");
        String mobile = getIntent().getStringExtra("mobile");

        etName.setText(name);
        etEmail.setText(email);
        etPhone.setText(mobile);

        btnUpdate.setOnClickListener(v ->
        {
            String newName = etName.getText().toString().trim();
            String newMobile = etPhone.getText().toString().trim();
            String newEmail=etEmail.getText().toString().trim();

            if (newName.isEmpty()) {
                etName.setError("Enter name");
                etName.requestFocus();
                return;
            }

            if (newEmail.isEmpty())
            {
                etEmail.setError("Enter Email");
                etEmail.requestFocus();
                return;
            }

            if (newMobile.isEmpty())
            {
                etPhone.setError("Enter mobile number");
                etPhone.requestFocus();
                return;
            }
            String uid = mAuth.getCurrentUser().getUid();

            Map<String, Object> updates = new HashMap<>();
            updates.put("fullName", newName);
            updates.put("email", newEmail);
            updates.put("mobile", newMobile);

            db.collection("users").document(uid)
                    .update(updates)
                    .addOnSuccessListener(aVoid ->
                    {

                        Toast.makeText(this, "Profile updated successfully", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e ->
                    {
                        Toast.makeText(this, "Update failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        });
    }
}
