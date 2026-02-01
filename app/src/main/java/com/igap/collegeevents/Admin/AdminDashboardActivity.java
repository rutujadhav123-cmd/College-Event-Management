package com.igap.collegeevents.Admin;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.igap.collegeevents.R;

public class AdminDashboardActivity extends AppCompatActivity
{
    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        //EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin_dashboard);
    }
    public void manageEvents(View view)
    {
        Intent intent=new Intent(this, AddEventActivity.class);
        startActivity(intent);
    }
    public void viewUsers(View view)
    {
        Intent intent=new Intent(this, ViewUsersActivity.class);
        startActivity(intent);
    }
    public void logoutAdmin(View view)
    {
        FirebaseAuth.getInstance().signOut();
        Intent intent=new Intent(this, LoginActivity.class);
        startActivity(intent);
    }
    public void myProfile(View view)
    {
        Intent intent=new Intent(this, AdminProfileActivity.class);
        startActivity(intent);
    }
}