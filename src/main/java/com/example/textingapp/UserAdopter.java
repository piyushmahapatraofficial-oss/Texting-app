package com.example.textingapp;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import de.hdodenhof.circleimageview.CircleImageView; // Make sure this import is here

public class UserAdopter extends RecyclerView.Adapter<UserAdopter.UserViewHolder> { // Use UserViewHolder here

    // Use a generic Context, not MainActivity specifically
    Context context;
    ArrayList<Users> usersArrayList;



    // Updated constructor
    public UserAdopter(Context context, ArrayList<Users> usersArrayList) {
        this.context = context;
        this.usersArrayList = usersArrayList;
    }



    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) { // Use UserViewHolder here
        // Correct way to inflate the layout
        View view = LayoutInflater.from(context).inflate(R.layout.user_item, parent, false);
        return new UserViewHolder(view); // Use UserViewHolder here
    }



    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        Users user = usersArrayList.get(position);

        holder.username.setText(user.getName());

        // --- START OF FIX ---
        // If there is a last message, show it. Otherwise, show the status.
        if (user.getLastMessage() != null && !user.getLastMessage().isEmpty()) {
            holder.userstatus.setText(user.getLastMessage());
        } else {
            // Fallback to showing the status if there are no messages
            holder.userstatus.setText(user.getStatus());
        }
        // --- END OF FIX ---

        // Load profile image using Glide or Picasso
        // Example: Glide.with(context).load(user.getImageUrl()).into(holder.profileImage);

        // This logic for the green/gray dot remains the same
        // This logic for the green/gray dot is now corrected
        if (user.getStatus() != null && user.getStatus().equals("available")) { // <-- This word was changed
            holder.status_on.setVisibility(View.VISIBLE);
            holder.status_off.setVisibility(View.GONE);
        } else {
            holder.status_on.setVisibility(View.GONE);
            holder.status_off.setVisibility(View.VISIBLE);
        }


        holder.itemView.setOnClickListener(v -> {
            // ... your existing click listener code remains the same
            int clickedPosition = holder.getAdapterPosition();
            if (clickedPosition != RecyclerView.NO_POSITION) {
                Users clickedUser = usersArrayList.get(clickedPosition);
                Intent intent = new Intent(context, Chatscreen.class);
                intent.putExtra("name", clickedUser.getName());
                intent.putExtra("uid", clickedUser.getId());
                context.startActivity(intent);
            }
        });
    }





    @Override
    public int getItemCount() {
        return usersArrayList.size();
    }

    // Renamed the class to UserViewHolder and added all the necessary views
    public class UserViewHolder extends RecyclerView.ViewHolder {
        CircleImageView profileImage; // Changed name for clarity and corrected the type
        TextView username;
        TextView userstatus;
        CircleImageView status_on;  // Added this view
        CircleImageView status_off; // Added this view

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);

            // Find all the views by their ID from the user_item.xml layout
            profileImage = itemView.findViewById(R.id.profilerg);
            username = itemView.findViewById(R.id.username);
            userstatus = itemView.findViewById(R.id.userstatus);
            status_on = itemView.findViewById(R.id.status_on);
            status_off = itemView.findViewById(R.id.status_off);
        }

    }
}
