package com.example.textingapp;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast; // Import Toast for error handling

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class Chatscreen extends AppCompatActivity {

    // ... (Your other variable declarations)
    String reciverUid, reciverName, SenderUID;
    TextView recivername;
    CardView Sendbtn;
    EditText textmsg;

    FirebaseAuth firebaseAuth;
    FirebaseDatabase database;

    String senderroom, receiverroom;
    RecyclerView msgadpterRecyclerView;
    ChatAdopter adapter;
    ArrayList<msg_model> messageArraylist;

    // --- FIX 1: Declare the listener and reference as member variables ---
    DatabaseReference chatReference;
    ValueEventListener chatValueEventListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_chatscreen);

        database = FirebaseDatabase.getInstance();
        firebaseAuth = FirebaseAuth.getInstance();

        // Immediately check if user is logged in
        if (firebaseAuth.getCurrentUser() == null) {
            Toast.makeText(this, "User not logged in.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Initialize Views
        reciverName = getIntent().getStringExtra("name");
        reciverUid = getIntent().getStringExtra("uid");
        SenderUID = firebaseAuth.getCurrentUser().getUid();

        recivername = findViewById(R.id.Receivername);
        Sendbtn = findViewById(R.id.sendbtnn);
        textmsg = findViewById(R.id.textmsg);
        msgadpterRecyclerView = findViewById(R.id.msgadpter);

        // Setup data structures
        messageArraylist = new ArrayList<>();
        recivername.setText(reciverName);
        senderroom = SenderUID + reciverUid;
        receiverroom = reciverUid + SenderUID;

        // Setup RecyclerView
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        msgadpterRecyclerView.setLayoutManager(layoutManager);
        adapter = new ChatAdopter(this, messageArraylist);
        msgadpterRecyclerView.setAdapter(adapter);

        // --- FIX 2: Define and attach the listener ONCE in onCreate ---
        chatReference = database.getReference().child("chats").child(senderroom).child("Messages");

        chatValueEventListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                messageArraylist.clear(); // Clear the list to prevent duplicates on each update
                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    msg_model message = dataSnapshot.getValue(msg_model.class);
                    if (message != null) {
                        messageArraylist.add(message);
                    }
                }
                adapter.notifyDataSetChanged(); // Notify the adapter of the new data set
                if (!messageArraylist.isEmpty()) {
                    msgadpterRecyclerView.scrollToPosition(messageArraylist.size() - 1);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(Chatscreen.this, "Failed to load messages.", Toast.LENGTH_SHORT).show();
            }
        };

        // Attach the listener
        chatReference.addValueEventListener(chatValueEventListener);

        // Setup Send Button Click Listener
        // In Chatscreen.java

// Inside the Sendbtn.setOnClickListener lambda
        Sendbtn.setOnClickListener(v -> {
            // ... (your existing code to get the message, date, etc.)
            String msg = textmsg.getText().toString();
            if (msg.isEmpty()) {
                // ...
                return;
            }
            textmsg.setText("");
            Date date = new Date();
            long timestamp = date.getTime();
            msg_model model = new msg_model(SenderUID, reciverUid, msg, timestamp);

            // Create a map to hold the last message details
            Map<String, Object> lastMsgDetails = new HashMap<>();
            lastMsgDetails.put("lastMessage", msg);
            lastMsgDetails.put("lastMessageTimestamp", timestamp);

            // --- START OF THE FIX ---
            // Safely update the last message for BOTH users without deleting other fields.
            database.getReference().child("Users").child(SenderUID).updateChildren(lastMsgDetails);
            database.getReference().child("Users").child(reciverUid).updateChildren(lastMsgDetails); // Use updateChildren() here!
            // --- END OF THE FIX ---

            // This part for sending the message to the "chats" node is correct and remains the same.
            database.getReference().child("chats").child(senderroom).child("Messages").push()
                    .setValue(model).addOnSuccessListener(aVoid ->
                            database.getReference().child("chats").child(receiverroom).child("Messages").push()
                                    .setValue(model)
                    );
        });


        // ... (Your ViewCompat code)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    // --- FIX 3: Detach the listener when the activity is destroyed ---
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (chatReference != null && chatValueEventListener != null) {
            chatReference.removeEventListener(chatValueEventListener);
        }
    }
}
