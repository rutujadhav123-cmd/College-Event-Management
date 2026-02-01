package com.igap.collegeevents.Admin;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.igap.collegeevents.R;
import com.igap.collegeevents.Student.StudentDashboardActivity;

public class SplashScreenActivity extends AppCompatActivity
{

    FirebaseAuth mAuth;
    FirebaseFirestore db;
    ImageView splashLogo;
    TextView splashTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash_screen);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        splashLogo = findViewById(R.id.splashLogo);
        splashTitle = findViewById(R.id.splashTitle);

        Animation fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in);
        Animation slideUp = AnimationUtils.loadAnimation(this, R.anim.slide_up);
        splashLogo.startAnimation(fadeIn);
        splashTitle.startAnimation(slideUp);


        new Handler().postDelayed(() ->
        {
            FirebaseUser user = mAuth.getCurrentUser();
            if (user != null)
            {
                checkUserRole(user.getUid());
            }
            else
            {
                startActivity(new Intent(SplashScreenActivity.this, LoginActivity.class));
                finish();
            }
        }, 2000);
    }

    private void checkUserRole(String uid)
    {
        db.collection("users").document(uid).get()
                .addOnSuccessListener(documentSnapshot ->
                {
                    if (documentSnapshot.exists())
                    {
                        String role = documentSnapshot.getString("role");
                        if ("admin".equalsIgnoreCase(role))
                        {
                            startActivity(new Intent(SplashScreenActivity.this, AdminDashboardActivity.class));
                        }
                        else if ("student".equalsIgnoreCase(role))
                        {
                            startActivity(new Intent(SplashScreenActivity.this, StudentDashboardActivity.class));
                        }
                    }
                    else
                    {
                        startActivity(new Intent(SplashScreenActivity.this,LoginActivity.class));
                    }
                    finish();
                })
                .addOnFailureListener(e ->
                {
                    startActivity(new Intent(SplashScreenActivity.this, LoginActivity.class));
                    finish();
                });
    }
}
