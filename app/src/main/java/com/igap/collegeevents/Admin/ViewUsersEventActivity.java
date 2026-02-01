package com.igap.collegeevents.Admin;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.igap.collegeevents.Adapter.UserEventAdapter;

import com.igap.collegeevents.R;
import com.igap.collegeevents.Adapter.Register;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class ViewUsersEventActivity extends AppCompatActivity
{

    RecyclerView recyclerView;
    List<Register> eventList = new ArrayList<>();
    FirebaseFirestore db;
    String userID, userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_users_event);

        recyclerView = findViewById(R.id.recyclerView);
        db = FirebaseFirestore.getInstance();

        userID = getIntent().getStringExtra("userID");
        userEmail = getIntent().getStringExtra("userEmail");

        if (userID != null) {
            fetchRegisteredEvents();
        } else {
            Toast.makeText(this, "Invalid user", Toast.LENGTH_SHORT).show();
        }
    }

    private void fetchRegisteredEvents() {
        db.collection("registrations")
                .whereEqualTo("userID", userID)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    eventList.clear();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        Register reg = doc.toObject(Register.class);
                        if (reg != null)
                        {
                            reg.setDocId(doc.getId());
                            eventList.add(reg);
                        }
                    }
                    recyclerView.setLayoutManager(new LinearLayoutManager(this));
                    recyclerView.setAdapter(new UserEventAdapter(this, eventList));
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
