package com.igap.collegeevents.Admin;

import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;
import com.igap.collegeevents.R;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

public class AddEventActivity extends AppCompatActivity
{
    EditText etTitle, etDescription, etDate;
    Button btnAddEvent;
    FirebaseFirestore db;
    ProgressDialog progressDialog;

    Calendar calendar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_event);

        etTitle = findViewById(R.id.etxtTitle);
        etDescription = findViewById(R.id.etxtDescription);
        etDate = findViewById(R.id.etxtDate);
        btnAddEvent = findViewById(R.id.btnAddEvent);

        db = FirebaseFirestore.getInstance();

        progressDialog = new ProgressDialog(this);
        progressDialog.setCancelable(false);
        progressDialog.setMessage("please Wait ");

        calendar = Calendar.getInstance();

        etDate.setFocusable(false);
        etDate.setOnClickListener(v ->
        {
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    AddEventActivity.this,
                    (view, selectedYear, selectedMonth, selectedDay) ->
                    {
                        calendar.set(Calendar.YEAR, selectedYear);
                        calendar.set(Calendar.MONTH, selectedMonth);
                        calendar.set(Calendar.DAY_OF_MONTH, selectedDay);

                        SimpleDateFormat sdf = new SimpleDateFormat("dd MMMM yyyy", Locale.getDefault());
                        etDate.setText(sdf.format(calendar.getTime()));
                    },
                    year, month, day
            );

            datePickerDialog.show();
        });

        btnAddEvent.setOnClickListener(v ->
        {
            String title = etTitle.getText().toString().trim();
            String description = etDescription.getText().toString().trim();
            String date = etDate.getText().toString().trim();

            if (title.isEmpty() || description.isEmpty() || date.isEmpty())
            {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }
            uploadEvent(title, description, date);
        });
    }

    private void uploadEvent(String title, String description, String date)
    {
        progressDialog.show();
        String id = db.collection("events").document().getId();

        HashMap<String, Object> event = new HashMap<>();
        event.put("id", id);
        event.put("title", title);
        event.put("description", description);
        event.put("date", date);
        event.put("createdAt", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date()));

        db.collection("events").document(id)
                .set(event)
                .addOnSuccessListener(aVoid ->
                {
                    progressDialog.dismiss();
                    Toast.makeText(this, "Event added successfully!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e ->
                {
                    progressDialog.dismiss();
                    Toast.makeText(this, "Failed to add event: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
