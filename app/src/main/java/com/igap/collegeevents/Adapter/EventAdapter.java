package com.igap.collegeevents.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.igap.collegeevents.R;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.EventViewHolder>
{
    private Context context;
    private List<Event> eventList;

    public EventAdapter(Context context, List<Event> eventList) {
        this.context = context;
        this.eventList = eventList;
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_events, parent, false);
        return new EventViewHolder(view);
    }


    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position)
    {
        Event event = eventList.get(position);

        holder.tvTitle.setText(event.getTitle());
        holder.tvDescription.setText(event.getDescription());
        holder.tvDate.setText("Date: " + event.getDate());

        holder.btnRegister.setOnClickListener(v ->
        {
            FirebaseAuth mAuth = FirebaseAuth.getInstance();
            FirebaseFirestore db = FirebaseFirestore.getInstance();

            String userId = mAuth.getCurrentUser().getUid();
            String userEmail = mAuth.getCurrentUser().getEmail();
            Event selectedEvent = eventList.get(holder.getAdapterPosition());

            db.collection("registrations")
                    .whereEqualTo("userID", userId)
                    .whereEqualTo("eventID", selectedEvent.getId())
                    .get()
                    .addOnSuccessListener(querySnapshot ->
                    {
                        if (!querySnapshot.isEmpty())
                        {
                            Toast.makeText(context, "You have already registered for this event (even if cancelled).", Toast.LENGTH_SHORT).show();
                        }
                        else
                        {
                            Map<String, Object> registration = new HashMap<>();
                            registration.put("eventID", selectedEvent.getId());
                            registration.put("eventTitle", selectedEvent.getTitle());
                            registration.put("status", "Pending");
                            registration.put("timestamp", FieldValue.serverTimestamp());
                            registration.put("userEmail", userEmail);
                            registration.put("userID", userId);

                            db.collection("registrations")
                                    .add(registration)
                                    .addOnSuccessListener(documentReference ->
                                    {
                                        Toast.makeText(context, "Successfully registered to the event!", Toast.LENGTH_SHORT).show();
                                    })
                                    .addOnFailureListener(e ->
                                    {
                                        Toast.makeText(context, "Registration failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                    });
                        }
                    })
                    .addOnFailureListener(e ->
                    {
                        Toast.makeText(context, "Error checking registration: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        });
    }


    @Override
    public int getItemCount() {
        return eventList.size();
    }

    public static class EventViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDescription, tvDate;
        Button btnRegister;

        public EventViewHolder(@NonNull View itemView)
        {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvDate = itemView.findViewById(R.id.tvDate);
            btnRegister=itemView.findViewById(R.id.btnRegister);
        }
    }
}

