package com.igap.collegeevents.Student;

import android.app.ProgressDialog;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.igap.collegeevents.R;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

public class SubmitReviewActivity extends AppCompatActivity {

    RatingBar ratingBar;
    EditText etComment;
    Button btnSubmit;
    ProgressDialog progressDialog;

    String eventId;
    FirebaseFirestore db;
    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_submit_review);

        ratingBar = findViewById(R.id.ratingBar);
        etComment = findViewById(R.id.etComment);
        btnSubmit = findViewById(R.id.btnSubmitReview);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        eventId = getIntent().getStringExtra("eventId");

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Submitting review...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        checkIfAlreadyReviewed();

        btnSubmit.setOnClickListener(v -> submitReview());
    }

    private void checkIfAlreadyReviewed()
    {
        String studentId = auth.getCurrentUser().getUid();

        progressDialog.show();
        db.collection("reviews")
                .whereEqualTo("eventId", eventId)
                .whereEqualTo("studentId", studentId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots ->
                {
                    progressDialog.dismiss();
                    if (!queryDocumentSnapshots.isEmpty())
                    {

                        Toast.makeText(this, "You have already submitted a review for this event", Toast.LENGTH_LONG).show();
                        btnSubmit.setEnabled(false);
                        btnSubmit.setAlpha(0.5f);
                        ratingBar.setIsIndicator(true);
                        etComment.setEnabled(false);


                        String existingComment = queryDocumentSnapshots.getDocuments().get(0).getString("comment");
                        Double existingRating = queryDocumentSnapshots.getDocuments().get(0).getDouble("rating");

                        if (existingComment != null)
                        {
                            etComment.setText(existingComment);
                        }
                        if (existingRating != null)
                        {
                            ratingBar.setRating(existingRating.floatValue());
                        }
                    }
                })
                .addOnFailureListener(e ->
                {
                    progressDialog.dismiss();
                    Toast.makeText(this, "Error checking review: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void submitReview()
    {
        float rating = ratingBar.getRating();
        String comment = etComment.getText().toString().trim();

        if (rating == 0) {
            Toast.makeText(this, "Please give a rating", Toast.LENGTH_SHORT).show();
            return;
        }

        progressDialog.show();

        String reviewId = db.collection("reviews").document().getId();
        String studentId = auth.getCurrentUser().getUid();

        HashMap<String, Object> review = new HashMap<>();
        review.put("id", reviewId);
        review.put("studentId", studentId);
        review.put("rating", rating);
        review.put("comment", comment);
        review.put("createdAt", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date()));

        db.collection("reviews").document(reviewId)
                .set(review)
                .addOnSuccessListener(aVoid ->
                {
                    progressDialog.dismiss();
                    Toast.makeText(this, "Review submitted successfully", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e ->
                {
                    progressDialog.dismiss();
                    Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
