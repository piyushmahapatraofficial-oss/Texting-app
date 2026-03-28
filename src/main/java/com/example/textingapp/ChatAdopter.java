package com.example.textingapp;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import java.util.ArrayList;

import de.hdodenhof.circleimageview.CircleImageView;

// FIX 1: Specify a generic but common base ViewHolder
public class ChatAdopter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    Context context;
    ArrayList<msg_model> chatadptArrayList;
    final int ITEM_SEND = 1;
    final int ITEM_RECIVE = 2;

    public ChatAdopter(Context context, ArrayList<msg_model> chatadptArrayList) {
        this.context = context;
        this.chatadptArrayList = chatadptArrayList;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == ITEM_SEND) {
            View view = LayoutInflater.from(context).inflate(R.layout.sender, parent, false);
            return new SenderViewHolder(view); // Corrected class name
        } else {
            View view = LayoutInflater.from(context).inflate(R.layout.receiver, parent, false);
            return new ReciverViewHolder(view); // Corrected class name
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        msg_model message = chatadptArrayList.get(position);

        // FIX 2: Check the instance of the holder, which is safer than checking view type
        if (holder instanceof SenderViewHolder) {
            SenderViewHolder senderHolder = (SenderViewHolder) holder;
            senderHolder.msgtxt.setText(message.getMessage());
        } else if (holder instanceof ReciverViewHolder) {
            ReciverViewHolder receiverHolder = (ReciverViewHolder) holder;
            receiverHolder.msgtxt.setText(message.getMessage());
            // You can also load profile image here if you have one
            // Glide.with(context).load(receiverProfileUrl).into(receiverHolder.circleImageView);
        }

        // Your long click listener for deleting messages remains the same
        holder.itemView.setOnLongClickListener(view -> {
            new AlertDialog.Builder(context).setTitle("Delete Message")
                    .setMessage("Are you sure you want to delete this message?")
                    .setPositiveButton("Yes", (dialogInterface, i) -> {
                        // Firebase delete logic would go here.
                        // You need the message ID and chat room ID.
                    }).setNegativeButton("No", (dialogInterface, i) -> dialogInterface.dismiss()).show();
            return true;
        });
    }

    @Override
    public int getItemCount() {
        // This is correct, no changes needed
        return chatadptArrayList != null ? chatadptArrayList.size() : 0;
    }

    @Override
    public int getItemViewType(int position) {
        msg_model message = chatadptArrayList.get(position);
        // This logic is correct, no changes needed
        if (FirebaseAuth.getInstance().getCurrentUser() != null &&
                FirebaseAuth.getInstance().getCurrentUser().getUid().equals(message.getSenderUid())) {
            return ITEM_SEND;
        } else {
            return ITEM_RECIVE;
        }
    }

    // FIX 3: Renamed ViewHolder classes to follow Java conventions (PascalCase)
    // ViewHolder for SENT messages
    class SenderViewHolder extends RecyclerView.ViewHolder {
        CircleImageView circleImageView;
        TextView msgtxt;

        public SenderViewHolder(@NonNull View itemView) {
            super(itemView);
            circleImageView = itemView.findViewById(R.id.profilerggg);
            msgtxt = itemView.findViewById(R.id.msgsendertyp);
        }
    }

    // ViewHolder for RECEIVED messages
    class ReciverViewHolder extends RecyclerView.ViewHolder {
        CircleImageView circleImageView;
        TextView msgtxt;

        public ReciverViewHolder(@NonNull View itemView) {
            super(itemView);
            circleImageView = itemView.findViewById(R.id.pro);
            msgtxt = itemView.findViewById(R.id.recivertextset);
        }
    }
}
