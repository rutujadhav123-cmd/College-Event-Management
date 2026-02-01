package com.igap.collegeevents.Adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.igap.collegeevents.R;
import com.igap.collegeevents.Student.SubmitReviewActivity;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RegisterAdapter extends RecyclerView.Adapter<RegisterAdapter.RegistrationViewHolder> {

    private Context context;
    private List<Register> registrationList;

    public RegisterAdapter(Context context, List<Register> registrationList) {
        this.context = context;
        this.registrationList = registrationList;
    }

    @NonNull
    @Override
    public RegistrationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_student_register, parent, false);
        return new RegistrationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RegistrationViewHolder holder, int position)
    {
        Register reg = registrationList.get(position);

        holder.tvEventTitle.setText(reg.getEventTitle());
        holder.tvStatus.setText("Status: " + reg.getStatus());


        holder.btnCancel.setVisibility(View.GONE);
        holder.btnReview.setVisibility(View.GONE);


        if (reg.getStatus().equalsIgnoreCase("Pending"))
        {
            holder.btnCancel.setVisibility(View.VISIBLE);

            holder.btnCancel.setOnClickListener(v -> {
                FirebaseFirestore db = FirebaseFirestore.getInstance();

                Map<String, Object> params = new HashMap<>();
                params.put("status", "Cancelled");

                db.collection("registrations")
                        .document(reg.getDocId())
                        .update(params)
                        .addOnSuccessListener(task -> {
                            reg.setStatus("Cancelled");
                            notifyItemChanged(position);
                            Toast.makeText(context, "Registration cancelled", Toast.LENGTH_SHORT).show();
                        })
                        .addOnFailureListener(e ->
                                Toast.makeText(context, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                        );
            });
        }

        else if (reg.getStatus().equalsIgnoreCase("Cancelled"))
        {
            holder.btnCancel.setVisibility(View.GONE);
            holder.btnReview.setVisibility(View.GONE);
        }
        else if (reg.getStatus().equalsIgnoreCase("Registered"))
        {
            holder.btnReview.setVisibility(View.VISIBLE);

            holder.btnReview.setOnClickListener(v -> {
                Intent intent = new Intent(context, SubmitReviewActivity.class);
                context.startActivity(intent);
            });
        }
    }

    @Override
    public int getItemCount() {
        return registrationList.size();
    }

    public static class RegistrationViewHolder extends RecyclerView.ViewHolder {
        TextView tvEventTitle, tvStatus;
        Button btnCancel, btnReview;

        public RegistrationViewHolder(@NonNull View itemView)
        {
            super(itemView);
            tvEventTitle = itemView.findViewById(R.id.tvEventTitle);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnCancel = itemView.findViewById(R.id.btnCancel);
            btnReview = itemView.findViewById(R.id.btnReview);
        }
    }
}
