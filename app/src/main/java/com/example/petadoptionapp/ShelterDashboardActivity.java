package com.example.petadoptionapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.List;

public class ShelterDashboardActivity extends AppCompatActivity {

    private RecyclerView recyclerViewRequests;
    private RequestAdapter requestAdapter;
    private List<AdoptionRequest> requestList;
    private DatabaseReference requestsRef, notificationsRef, petsRef, userAdoptionsRef;
    private FirebaseUser currentUser;
    private TextView tvEmptyState;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shelter_dashboard);

        // Initialize views
        recyclerViewRequests = findViewById(R.id.recyclerViewRequests);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        Button btnBack = findViewById(R.id.btnBackToMain);

        // Initialize Firebase
        currentUser = FirebaseAuth.getInstance().getCurrentUser();
        requestsRef = FirebaseDatabase.getInstance().getReference("AdoptionRequests");
        notificationsRef = FirebaseDatabase.getInstance().getReference("ShelterNotifications");
        petsRef = FirebaseDatabase.getInstance().getReference("Pets");
        userAdoptionsRef = FirebaseDatabase.getInstance().getReference("UserAdoptions");

        // Setup RecyclerView
        recyclerViewRequests.setLayoutManager(new LinearLayoutManager(this));
        requestList = new ArrayList<>();
        requestAdapter = new RequestAdapter(requestList, this::handleRequestAction);
        recyclerViewRequests.setAdapter(requestAdapter);

        // Load adoption requests for this shelter
        loadAdoptionRequests();

        // Back button
        btnBack.setOnClickListener(v -> finish());
    }

    private void loadAdoptionRequests() {
        if (currentUser == null) {
            Toast.makeText(this, "Please login as shelter owner", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String shelterUid = currentUser.getUid();

        // Query requests for this shelter with status "pending"
        requestsRef.orderByChild("shelterUid").equalTo(shelterUid)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        requestList.clear();

                        for (DataSnapshot requestSnapshot : snapshot.getChildren()) {
                            AdoptionRequest request = requestSnapshot.getValue(AdoptionRequest.class);
                            if (request != null && request.getStatus().equals("pending")) {
                                requestList.add(request);
                            }
                        }

                        requestAdapter.updateList(requestList);

                        // Show empty state if no requests
                        if (requestList.isEmpty()) {
                            tvEmptyState.setVisibility(View.VISIBLE);
                            recyclerViewRequests.setVisibility(View.GONE);
                        } else {
                            tvEmptyState.setVisibility(View.GONE);
                            recyclerViewRequests.setVisibility(View.VISIBLE);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(ShelterDashboardActivity.this, "Error loading requests: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void handleRequestAction(AdoptionRequest request, String action) {
        if (action.equals("approve")) {
            approveAdoptionRequest(request);
        } else if (action.equals("reject")) {
            rejectAdoptionRequest(request);
        }
    }

    private void approveAdoptionRequest(AdoptionRequest request) {
        // Update request status
        requestsRef.child(request.getRequestId()).child("status").setValue("approved")
                .addOnSuccessListener(aVoid -> {
                    // Remove from notifications
                    clearShelterNotification(request.getRequestId());

                    // Add to user's adoptions
                    addToUserAdoptions(request);

                    // Update pet status or remove from available pets
                    updatePetStatus(request.getPetId());

                    Toast.makeText(this, "✅ Request approved! " + request.getPetName() + " has been adopted.", Toast.LENGTH_LONG).show();

                    // Refresh the list
                    loadAdoptionRequests();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "❌ Failed to approve request: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void rejectAdoptionRequest(AdoptionRequest request) {
        // Update request status
        requestsRef.child(request.getRequestId()).child("status").setValue("rejected")
                .addOnSuccessListener(aVoid -> {
                    // Remove from notifications
                    clearShelterNotification(request.getRequestId());

                    Toast.makeText(this, "❌ Request rejected.", Toast.LENGTH_SHORT).show();

                    // Refresh the list
                    loadAdoptionRequests();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "❌ Failed to reject request: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void clearShelterNotification(String requestId) {
        notificationsRef.child(currentUser.getUid()).orderByChild("requestId").equalTo(requestId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        for (DataSnapshot notificationSnapshot : snapshot.getChildren()) {
                            notificationSnapshot.getRef().removeValue();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        // Silently fail - not critical
                    }
                });
    }

    private void addToUserAdoptions(AdoptionRequest request) {
        String adoptionId = userAdoptionsRef.child(request.getAdopterUid()).push().getKey();

        userAdoptionsRef.child(request.getAdopterUid()).child(adoptionId).setValue(new Object() {
            public String petId = request.getPetId();
            public String petName = request.getPetName();
            public String status = "approved";
            public String requestId = request.getRequestId();
            public long timestamp = System.currentTimeMillis();
        });
    }

    private void updatePetStatus(String petId) {
        // You can either remove the pet or mark it as adopted
        petsRef.child(petId).removeValue() // Remove from available pets
                .addOnFailureListener(e -> {
                    // If removal fails, try to mark as adopted
                    petsRef.child(petId).child("status").setValue("adopted");
                });
    }
}