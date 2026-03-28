package com.example.textingapp;

import android.os.Bundle;
import android.content.Intent;
import android.view.View;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

// You will need to add this import
import java.util.Collections;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    FirebaseAuth auth;
    RecyclerView mainUserRecyclerView;
    UserAdopter adp;
    FirebaseDatabase database;
    ArrayList<Users> usersArrayList;
    ImageView logoutimg;

    // --- (Step 1) DECLARE a reference for the status ---
    private DatabaseReference statusRef;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        database = FirebaseDatabase.getInstance();
        auth = FirebaseAuth.getInstance();

        // --- (Step 2) SETUP the status reference ---
        // Make sure there is a logged-in user before setting up presence
        if (auth.getCurrentUser() != null) {
            statusRef = database.getReference("Users").child(auth.getCurrentUser().getUid()).child("status");
        }


        DatabaseReference reference = database.getReference("Users");

        usersArrayList = new ArrayList<>();
        reference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                // --- It's important to clear the list before adding new data ---
                usersArrayList.clear();
                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    Users users = dataSnapshot.getValue(Users.class);
                    // --- Also, don't show yourself in the user list ---
                    if (users != null && !users.getId().equals(auth.getUid())) {
                        usersArrayList.add(users);
                    }
                }
                adp.notifyDataSetChanged();
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });


        logoutimg = findViewById(R.id.logoutimg);
        logoutimg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // --- (Step 3) SET status to "unavailable" BEFORE logging out ---
                if (statusRef != null) {
                    statusRef.setValue("unavailable");
                }
                auth.signOut();
                startActivity(new Intent(MainActivity.this, Registration.class));
                finish();
            }
        });



        mainUserRecyclerView = findViewById(R.id.mainUserRecyclerView);
        mainUserRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        adp = new UserAdopter(MainActivity.this,usersArrayList);

        mainUserRecyclerView.setAdapter(adp);


        if (auth.getCurrentUser() == null) {
            startActivity(new Intent(MainActivity.this, Registration.class));
            finish();
        }

    }

    // --- (Step 4) ADD onStart and onStop methods for lifecycle management ---

    @Override
    protected void onStart() {
        super.onStart();
        // When the app comes into view, set status to "available"
        if (statusRef != null) {
            statusRef.setValue("available");
            // Also, set the onDisconnect handler to manage unexpected closures
            statusRef.onDisconnect().setValue("unavailable");
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        // When the app goes into the background, set status to "unavailable"
        if (statusRef != null) {
            statusRef.setValue("unavailable");
        }
    }
}
