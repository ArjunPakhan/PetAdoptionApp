package com.example.petadoptionapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class AddPetActivity extends AppCompatActivity {

    EditText etName, etAge, etType, etBreed, etHealth, etShelterId;
    Button btnSubmit;
    DatabaseReference petsRef, userPetsRef;
    FirebaseUser currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_pet);

        etName = findViewById(R.id.etPetName);
        etAge = findViewById(R.id.etPetAge);
        etType = findViewById(R.id.etPetType);
        etBreed = findViewById(R.id.etPetBreed);
        etHealth = findViewById(R.id.etPetHealth);
        etShelterId = findViewById(R.id.etShelterId);
        btnSubmit = findViewById(R.id.btnSubmitPet);

        currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            petsRef = FirebaseDatabase.getInstance().getReference("Pets");
            userPetsRef = FirebaseDatabase.getInstance().getReference("UserPets");
        } else {
            Toast.makeText(this, "User not logged in!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        btnSubmit.setOnClickListener(v -> addPet());
    }

    private void addPet() {
        String name = etName.getText().toString().trim();
        String ageStr = etAge.getText().toString().trim();
        String type = etType.getText().toString().trim();
        String breed = etBreed.getText().toString().trim();
        String health = etHealth.getText().toString().trim();
        String shelterId = etShelterId.getText().toString().trim();

        if (name.isEmpty() || ageStr.isEmpty() || type.isEmpty() ||
                breed.isEmpty() || health.isEmpty() || shelterId.isEmpty()) {
            Toast.makeText(this, "Please fill all fields!", Toast.LENGTH_SHORT).show();
            return;
        }

        int age;
        try {
            age = Integer.parseInt(ageStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Age must be a number!", Toast.LENGTH_SHORT).show();
            return;
        }

        String petId = petsRef.push().getKey();
        if (petId == null) {
            Toast.makeText(this, "Error creating pet ID!", Toast.LENGTH_SHORT).show();
            return;
        }

        String uid = currentUser.getUid();

        // ✅ FIXED: Use the new constructor with UID parameter
        Pet pet = new Pet(petId, name, age, type, breed, health, shelterId, uid);

        petsRef.child(petId).setValue(pet)
                .addOnSuccessListener(aVoid -> {
                    // Also store under this user’s pets
                    userPetsRef.child(uid).child(petId).setValue(true);
                    Toast.makeText(this, "✅ Pet added successfully!", Toast.LENGTH_SHORT).show();
                    clearFields();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "❌ Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void clearFields() {
        etName.setText("");
        etAge.setText("");
        etType.setText("");
        etBreed.setText("");
        etHealth.setText("");
        etShelterId.setText("");
    }
}