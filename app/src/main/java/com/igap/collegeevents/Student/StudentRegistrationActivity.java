package com.igap.collegeevents.Student;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.igap.collegeevents.R;
import com.igap.collegeevents.Adapter.Register;
import com.igap.collegeevents.Adapter.RegisterAdapter;

import java.util.ArrayList;
import java.util.List;

public class StudentRegistrationActivity extends AppCompatActivity
{

List registerList=new ArrayList<>();
FirebaseFirestore db;
FirebaseAuth mAuth;

RecyclerView recyclerView;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        //EdgeToEdge.enable(this);
        setContentView(R.layout.activity_student_registration);

        recyclerView=findViewById(R.id.recyclerview);

        db=FirebaseFirestore.getInstance();
        mAuth=FirebaseAuth.getInstance();

        registerList=new ArrayList<Register>();

        fetchMyRegistrations();

    }

    private void fetchMyRegistrations()
    {
            String userID=mAuth.getCurrentUser().getUid();

            db.collection("registrations")
                    .whereEqualTo("userID",userID)
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots ->
                    {
                        registerList.clear();
                        for (DocumentSnapshot doc : queryDocumentSnapshots)
                        {
                            Register register=doc.toObject(Register.class);
                            if(register!=null)
                            {
                                register.setDocId(doc.getId());
                                registerList.add(register);
                            }
                        }
                        recyclerView.setLayoutManager(new LinearLayoutManager(this));
                        recyclerView.setAdapter(new RegisterAdapter(this,registerList));
                    })
                    .addOnFailureListener(e ->
                    {
                        Toast.makeText(this, "Error to fetching your events ", Toast.LENGTH_SHORT).show();
                    });
    }
}