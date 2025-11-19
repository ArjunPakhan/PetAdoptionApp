package com.example.petadoptionapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class PetDetailsActivity extends AppCompatActivity {

    private TextView tvName, tvType, tvBreed, tvAge, tvHealth, tvShelter;
    private Button btnAdopt, btnBack;
    private Pet pet;

    private DatabaseReference requestsRef, notificationsRef;
    private FirebaseUser currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pet_details);

        // 🔹 Bind Views
        tvName = findViewById(R.id.tvPetName);
        tvType = findViewById(R.id.tvPetType);
        tvBreed = findViewById(R.id.tvPetBreed);
        tvAge = findViewById(R.id.tvPetAge);
        tvHealth = findViewById(R.id.tvPetHealth);
        tvShelter = findViewById(R.id.tvShelterId);
        btnAdopt = findViewById(R.id.btnAdoptPet);
        btnBack = findViewById(R.id.btnBackToAllPets);

        currentUser = FirebaseAuth.getInstance().getCurrentUser();
        requestsRef = FirebaseDatabase.getInstance().getReference("AdoptionRequests");
        notificationsRef = FirebaseDatabase.getInstance().getReference("ShelterNotifications");

        // ✅ Get Pet details from Intent
        // In PetDetailsActivity.java - Update the pet creation:
        if (getIntent() != null && getIntent().hasExtra("petName")) {
            String ownerUid = getIntent().getStringExtra("petOwnerUid");

            // ✅ Create a unique ID for the pet
            String petUid = getIntent().getStringExtra("petName") + "_" + getIntent().getStringExtra("petShelterId");

            pet = new Pet(
                    petUid, // ✅ ADD UID as first parameter
                    getIntent().getStringExtra("petName"),
                    getIntent().getIntExtra("petAge", 0),
                    getIntent().getStringExtra("petType"),
                    getIntent().getStringExtra("petBreed"),
                    getIntent().getStringExtra("petHealth"),
                    getIntent().getStringExtra("petShelterId"),
                    ownerUid
            );
            displayPetDetails();
        }

        // ✅ Check if user already requested this pet
        if (currentUser != null) {
            setupAdoptionButton();
        }

        // ✅ Adopt Button Action - Now opens request dialog
        btnAdopt.setOnClickListener(v -> adoptPet());

        // 🔙 Back Button Action
        btnBack.setOnClickListener(v -> finish());
    }

    private void displayPetDetails() {
        tvName.setText(pet.getName());
        tvType.setText("Type: " + pet.getType());
        tvBreed.setText("Breed: " + pet.getBreed());
        tvAge.setText("Age: " + pet.getAge() + " years");
        tvHealth.setText("Health: " + pet.getHealth());
        tvShelter.setText("Shelter ID: " + pet.getShelterId());
    }

    private void setupAdoptionButton() {
        if (currentUser == null) return;

        String uid = currentUser.getUid();

        // Check if user already requested this pet
        requestsRef.orderByChild("adopterUid").equalTo(uid).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                boolean hasPendingRequest = false;
                for (DataSnapshot requestSnapshot : snapshot.getChildren()) {
                    AdoptionRequest request = requestSnapshot.getValue(AdoptionRequest.class);
                    if (request != null && request.getPetId().equals(pet.getUid()) && request.getStatus().equals("pending")) {
                        hasPendingRequest = true;
                        break;
                    }
                }

                if (hasPendingRequest) {
                    btnAdopt.setEnabled(false);
                    btnAdopt.setText("⏳ Request Pending");
                } else {
                    btnAdopt.setEnabled(true);
                    btnAdopt.setText("🐾 Request Adoption");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(PetDetailsActivity.this, "Error checking requests", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void adoptPet() {
        if (currentUser == null) {
            Toast.makeText(this, "You must be logged in to adopt!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create adoption request dialog
        showAdoptionRequestDialog();
    }

    private void showAdoptionRequestDialog() {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Adoption Request for " + pet.getName());

        // Set up the input
        final EditText input = new EditText(this);
        input.setHint("Tell the shelter why you'd like to adopt " + pet.getName() + "...");
        input.setMinLines(3);
        input.setGravity(android.view.Gravity.TOP | android.view.Gravity.START);
        builder.setView(input);

        builder.setPositiveButton("Send Request", (dialog, which) -> {
            String message = input.getText().toString().trim();
            if (message.isEmpty()) {
                message = "I would love to adopt " + pet.getName() + "!";
            }
            createAdoptionRequest(message);
        });
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());

        builder.show();
    }

    private void createAdoptionRequest(String message) {
        String requestId = requestsRef.push().getKey();

        // Get adopter info
        String adopterUid = currentUser.getUid();
        String adopterEmail = currentUser.getEmail();
        String adopterName = currentUser.getDisplayName();
        if (adopterName == null || adopterName.isEmpty()) {
            adopterName = "Pet Lover"; // Default name
        }

        // Note: You'll need to add getUid() method to your Pet class
        // For now, I'll use pet name as identifier, but you should add uid to Pet class
        String petId = pet.getName() + "_" + pet.getShelterId(); // Temporary ID

        AdoptionRequest request = new AdoptionRequest(
                requestId,
                petId,
                pet.getName(),
                adopterUid,
                adopterName,
                adopterEmail,
                pet.getOwnerUid(),
                "Happy Paws Shelter", // You might want to store shelter name in Pet class
                message
        );

        requestsRef.child(requestId).setValue(request)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "✅ Adoption request sent!", Toast.LENGTH_LONG).show();
                    btnAdopt.setEnabled(false);
                    btnAdopt.setText("⏳ Request Pending");

                    // Create notification for shelter
                    createShelterNotification(requestId);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "❌ Failed to send request: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void createShelterNotification(String requestId) {
        String notificationId = notificationsRef.child(pet.getOwnerUid()).push().getKey();

        // Create notification object
        DatabaseReference notificationRef = notificationsRef.child(pet.getOwnerUid()).child(notificationId);
        notificationRef.child("type").setValue("new_request");
        notificationRef.child("requestId").setValue(requestId);
        notificationRef.child("petName").setValue(pet.getName());
        notificationRef.child("adopterName").setValue(currentUser.getDisplayName() != null ? currentUser.getDisplayName() : "Pet Lover");
        notificationRef.child("timestamp").setValue(System.currentTimeMillis());
        notificationRef.child("read").setValue(false);
    }
}