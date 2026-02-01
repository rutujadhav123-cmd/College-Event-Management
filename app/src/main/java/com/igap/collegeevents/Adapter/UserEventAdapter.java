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

import com.google.firebase.firestore.FirebaseFirestore;
import com.igap.collegeevents.Adapter.Register;
import com.igap.collegeevents.R;

import java.util.List;
public class UserEventAdapter extends RecyclerView.Adapter<UserEventAdapter.EventViewHolder>
{
    private Context context;
    private List<Register> registerList;
    public UserEventAdapter(Context context, List<Register> registerList) {
        this.context = context;
        this.registerList = registerList;
    }
    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType)
    {
        View view = LayoutInflater.from(context).inflate(R.layout.item_user_event, parent, false);
        return new EventViewHolder(view);
    }
    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position)
    {
        Register reg = registerList.get(position);
        holder.tvEventTitle.setText(reg.getEventTitle());
        holder.tvStatus.setText("Status: " + reg.getStatus());

        holder.btnApprove.setOnClickListener(v ->
        {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            Register selectedReg = registerList.get(holder.getAdapterPosition());

            db.collection("registrations")
                    .document(selectedReg.getDocId())
                    .update("status", "Registered")
                    .addOnSuccessListener(aVoid ->
                    {
                        selectedReg.setStatus("Registered");
                        notifyItemChanged(holder.getAdapterPosition());
                        Toast.makeText(context, "User approved successfully for this event!", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(context, "Approval failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        });

        if(reg.getStatus().equalsIgnoreCase("Registered")||reg.getStatus().equalsIgnoreCase("Cancelled"))
        {
            holder.btnApprove.setVisibility(View.GONE);
        }
    }
    @Override
    public int getItemCount() {
        return registerList.size();
    }

    static class EventViewHolder extends RecyclerView.ViewHolder
    {
        TextView tvEventTitle, tvStatus;
        Button btnApprove;

        public EventViewHolder(@NonNull View itemView)
        {
            super(itemView);
            tvEventTitle = itemView.findViewById(R.id.tvEventTitle);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnApprove=itemView.findViewById(R.id.btnApprove);
        }
    }
}
