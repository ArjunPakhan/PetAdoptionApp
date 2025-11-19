package com.example.petadoptionapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class RequestAdapter extends RecyclerView.Adapter<RequestAdapter.RequestViewHolder> {

    private List<AdoptionRequest> requestList;
    private OnRequestActionListener actionListener;

    public interface OnRequestActionListener {
        void onRequestAction(AdoptionRequest request, String action);
    }

    public RequestAdapter(List<AdoptionRequest> requestList, OnRequestActionListener actionListener) {
        this.requestList = requestList;
        this.actionListener = actionListener;
    }

    @NonNull
    @Override
    public RequestViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_adoption_request, parent, false);
        return new RequestViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RequestViewHolder holder, int position) {
        AdoptionRequest request = requestList.get(position);

        holder.tvPetName.setText(request.getPetName());
        holder.tvAdopterName.setText("Adopter: " + request.getAdopterName());
        holder.tvAdopterEmail.setText("Email: " + request.getAdopterEmail());
        holder.tvMessage.setText("Message: " + request.getMessage());

        // Format timestamp
        String time = new SimpleDateFormat("MMM dd, yyyy - hh:mm a", Locale.getDefault())
                .format(new Date(request.getTimestamp()));
        holder.tvTime.setText("Requested: " + time);

        // Approve button
        holder.btnApprove.setOnClickListener(v -> {
            if (actionListener != null) {
                actionListener.onRequestAction(request, "approve");
            }
        });

        // Reject button
        holder.btnReject.setOnClickListener(v -> {
            if (actionListener != null) {
                actionListener.onRequestAction(request, "reject");
            }
        });
    }

    @Override
    public int getItemCount() {
        return requestList.size();
    }

    public void updateList(List<AdoptionRequest> updatedList) {
        this.requestList = updatedList;
        notifyDataSetChanged();
    }

    public static class RequestViewHolder extends RecyclerView.ViewHolder {
        TextView tvPetName, tvAdopterName, tvAdopterEmail, tvMessage, tvTime;
        Button btnApprove, btnReject;

        public RequestViewHolder(@NonNull View itemView) {
            super(itemView);
            tvPetName = itemView.findViewById(R.id.tvPetName);
            tvAdopterName = itemView.findViewById(R.id.tvAdopterName);
            tvAdopterEmail = itemView.findViewById(R.id.tvAdopterEmail);
            tvMessage = itemView.findViewById(R.id.tvMessage);
            tvTime = itemView.findViewById(R.id.tvTime);
            btnApprove = itemView.findViewById(R.id.btnApprove);
            btnReject = itemView.findViewById(R.id.btnReject);
        }
    }
}