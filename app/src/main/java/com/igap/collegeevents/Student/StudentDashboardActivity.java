package com.igap.collegeevents.Student;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.igap.collegeevents.Admin.LoginActivity;
import com.igap.collegeevents.Student.ViewEventActivity;
import com.igap.collegeevents.R;

public class StudentDashboardActivity extends AppCompatActivity
{

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_dashboard);
    }

    public void logoutStudent(View view)
    {
        FirebaseAuth.getInstance().signOut();
        Intent intent=new Intent(this, LoginActivity.class);
        startActivity(intent);
    }
    public void myProfile(View view)
    {
        Intent intent=new Intent(this, StudentProfileActivity.class);
        startActivity(intent);
    }

    public void viewEvents(View view)
    {
        Intent intent=new Intent(this, ViewEventActivity.class);
        startActivity(intent);
    }

    public void myRegistrations(View view)
    {
        Intent intent=new Intent(this, StudentRegistrationActivity.class);
        startActivity(intent);
    }
}