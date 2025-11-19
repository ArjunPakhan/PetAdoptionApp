package com.example.petadoptionapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class MainActivity extends AppCompatActivity {

    Button btnAddPet, btnViewPets, btnAdoptedPets, btnExit, btnLogout;
    FirebaseAuth mAuth;
    DatabaseReference usersRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        FirebaseApp.initializeApp(this);
        mAuth = FirebaseAuth.getInstance();
        usersRef = FirebaseDatabase.getInstance().getReference("Users");

        btnAddPet = findViewById(R.id.btnAddPet);
        btnViewPets = findViewById(R.id.btnViewPets);
        btnAdoptedPets = findViewById(R.id.btnAdoptedPets);
        btnExit = findViewById(R.id.btnExit);
        btnLogout = findViewById(R.id.btnLogout);

        // Set up role-based UI
        setupRoleBasedUI();

        // Add Pet Screen
        btnAddPet.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddPetActivity.class);
            startActivity(intent);
        });

        // View All Pets Screen
        btnViewPets.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ViewPetsActivity.class);
            startActivity(intent);
        });

        // View Adopted Pets Screen
        btnAdoptedPets.setOnClickListener(v -> {
            // This will open different activities based on user role
            openRoleSpecificActivity();
        });

        // Exit App
        btnExit.setOnClickListener(v -> {
            Toast.makeText(MainActivity.this, "Exiting...", Toast.LENGTH_SHORT).show();
            finish();
        });

        // Logout
        btnLogout.setOnClickListener(v -> {
            mAuth.signOut(); // Sign out from Firebase
            Toast.makeText(MainActivity.this, "Logged out successfully", Toast.LENGTH_SHORT).show();

            // Redirect to LoginActivity
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void setupRoleBasedUI() {
        if (mAuth.getCurrentUser() == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        String currentUserUid = mAuth.getCurrentUser().getUid();

        usersRef.child(currentUserUid).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    User user = snapshot.getValue(User.class);
                    if (user != null) {
                        String role = user.getRole();

                        if (role.equals("shelter")) {
                            setupShelterUI();
                        } else {
                            setupAdopterUI();
                        }
                    }
                } else {
                    // User data not found, default to adopter
                    setupAdopterUI();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(MainActivity.this, "Error loading user role", Toast.LENGTH_SHORT).show();
                // Default to adopter UI on error
                setupAdopterUI();
            }
        });
    }

    private void setupShelterUI() {
        // Shelter users can add pets and see their shelter pets
        btnAddPet.setVisibility(View.VISIBLE);
        btnAdoptedPets.setText("🏠 My Shelter Pets");
        Toast.makeText(this, "Shelter Owner Mode", Toast.LENGTH_SHORT).show();
    }

    private void setupAdopterUI() {
        // Adopter users cannot add pets, only view and adopt
        btnAddPet.setVisibility(View.GONE);
        btnAdoptedPets.setText("🐾 My Adopted Pets");
        Toast.makeText(this, "Pet Adopter Mode", Toast.LENGTH_SHORT).show();
    }

    private void openRoleSpecificActivity() {
        String currentUserUid = mAuth.getCurrentUser().getUid();

        usersRef.child(currentUserUid).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    User user = snapshot.getValue(User.class);
                    if (user != null) {
                        String role = user.getRole();

                        if (role.equals("shelter")) {
                            // Open Shelter Dashboard for request management
                            Intent intent = new Intent(MainActivity.this, ShelterDashboardActivity.class);
                            startActivity(intent);
                        } else {
                            // Open My Adopted Pets for adopters
                            Intent intent = new Intent(MainActivity.this, AdoptedPetsActivity.class);
                            startActivity(intent);
                        }
                    }
                } else {
                    // Default to adopted pets
                    Intent intent = new Intent(MainActivity.this, AdoptedPetsActivity.class);
                    startActivity(intent);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Default to adopted pets on error
                Intent intent = new Intent(MainActivity.this, AdoptedPetsActivity.class);
                startActivity(intent);
            }
        });
    }
}