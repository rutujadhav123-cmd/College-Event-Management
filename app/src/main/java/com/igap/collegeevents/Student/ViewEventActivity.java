package com.igap.collegeevents.Student;

import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.igap.collegeevents.Adapter.Event;
import com.igap.collegeevents.Adapter.EventAdapter;
import com.igap.collegeevents.R;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class ViewEventActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    EventAdapter adapter;
    List<Event> eventList;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_event);

        recyclerView = findViewById(R.id.recyclerViewEvents);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        eventList = new ArrayList<>();
        adapter = new EventAdapter(this, eventList);
        recyclerView.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();

        loadEventsRealtime();
    }

    private void loadEventsRealtime() {
        db.collection("events")
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(@Nullable QuerySnapshot value, @Nullable FirebaseFirestoreException error) {
                        if (error != null) {
                            Toast.makeText(ViewEventActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                            return;
                        }

                        if (value != null)
                        {
                            eventList.clear();

                            for (QueryDocumentSnapshot doc : value)
                            {
                                String id = doc.getId();
                                String title = doc.getString("title");
                                String description = doc.getString("description");
                                String dateStr = doc.getString("date");


                                if (!isEventExpired(dateStr))
                                {
                                    eventList.add(new Event(id, title, description, dateStr));
                                }
                            }

                            adapter.notifyDataSetChanged();

                            if (eventList.isEmpty()) {
                                Toast.makeText(ViewEventActivity.this, "No upcoming events", Toast.LENGTH_SHORT).show();
                            }
                        }
                    }
                });
    }

    private boolean isEventExpired(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) return false;

        String[] patterns = {"dd MMMM yyyy", "dd-MM-yyyy", "dd/MM/yyyy"};
        Date eventDate = null;

        for (String pattern : patterns)
        {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat(pattern, Locale.ENGLISH);
                sdf.setTimeZone(TimeZone.getTimeZone("Asia/Kolkata"));
                eventDate = sdf.parse(dateStr.trim());
                if (eventDate != null) break;
            } catch (ParseException ignored) {}
        }

        if (eventDate == null) return false;

        SimpleDateFormat onlyDate = new SimpleDateFormat("yyyyMMdd", Locale.ENGLISH);
        int eventInt = Integer.parseInt(onlyDate.format(eventDate));
        int todayInt = Integer.parseInt(onlyDate.format(new Date()));

        return eventInt < todayInt;
    }
}
