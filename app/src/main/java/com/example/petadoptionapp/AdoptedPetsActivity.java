package com.example.petadoptionapp;

import android.os.Bundle;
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

public class AdoptedPetsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private PetAdapter petAdapter;
    private List<Pet> adoptedPetsList;
    private DatabaseReference adoptedRef;
    private FirebaseUser currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_adopted_pets);

        // Initialize
        recyclerView = findViewById(R.id.recyclerViewAdoptedPets);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adoptedPetsList = new ArrayList<>();

        currentUser = FirebaseAuth.getInstance().getCurrentUser();
        adoptedRef = FirebaseDatabase.getInstance().getReference("AdoptedPets");

        // Setup adapter
        petAdapter = new PetAdapter(adoptedPetsList);
        recyclerView.setAdapter(petAdapter);

        loadAdoptedPets();
    }

    private void loadAdoptedPets() {
        if (currentUser == null) {
            Toast.makeText(this, "Please login to view adopted pets", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String userUid = currentUser.getUid();

        adoptedRef.child(userUid).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                adoptedPetsList.clear();

                if (!snapshot.exists()) {
                    Toast.makeText(AdoptedPetsActivity.this, "You haven't adopted any pets yet", Toast.LENGTH_SHORT).show();
                    return;
                }

                for (DataSnapshot adoptedSnapshot : snapshot.getChildren()) {
                    Pet adoptedPet = adoptedSnapshot.getValue(Pet.class);
                    if (adoptedPet != null) {
                        adoptedPetsList.add(adoptedPet);
                    }
                }

                petAdapter.updateList(adoptedPetsList);

                if (adoptedPetsList.isEmpty()) {
                    Toast.makeText(AdoptedPetsActivity.this, "No adopted pets found", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(AdoptedPetsActivity.this, "Error loading adopted pets: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}