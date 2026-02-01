package com.igap.collegeevents.Admin;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.igap.collegeevents.Adapter.User;
import com.igap.collegeevents.Adapter.UserAdapter;
import com.igap.collegeevents.R;
import com.igap.collegeevents.Admin.ViewUsersEventActivity;

import java.util.ArrayList;
import java.util.List;

public class ViewUsersActivity extends AppCompatActivity
{
    List userList;
    FirebaseFirestore db;
    FirebaseAuth mAuth;
    RecyclerView recyclerView;
    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_users);

        recyclerView=findViewById(R.id.recyclerView);

        mAuth=FirebaseAuth.getInstance();
        db=FirebaseFirestore.getInstance();
        userList=new ArrayList();

        fetchUsers();
    }
    private void fetchUsers()
    {
        db.collection("users")
                .whereEqualTo("role", "student")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots ->
                {
                    userList.clear();
                    for (DocumentSnapshot doc : queryDocumentSnapshots)
                    {
                        User user = doc.toObject(User.class);
                        user.setUid(doc.getId());
                        userList.add(user);
                    }
                  recyclerView.setLayoutManager(new LinearLayoutManager(this));
                    recyclerView.setAdapter(new UserAdapter(this,userList));
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error fetching users: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}
