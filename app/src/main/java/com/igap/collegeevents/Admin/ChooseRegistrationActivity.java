package com.igap.collegeevents.Admin;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

import com.igap.collegeevents.R;

public class ChooseRegistrationActivity extends AppCompatActivity {

    Button btnStudent, btnAdmin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_choose_registration);

        btnStudent = findViewById(R.id.btnRegisterStudent);
        btnAdmin = findViewById(R.id.btnRegisterAdmin);

        btnStudent.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterAsStudentActivity.class));
        });

        btnAdmin.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterAsAdminActivity.class));
        });
    }
}
