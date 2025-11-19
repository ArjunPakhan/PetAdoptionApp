package com.example.petadoptionapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class RegisterActivity extends AppCompatActivity {

    private TextInputEditText etEmail, etPassword, etShelterName;
    private TextInputLayout layoutShelterName;
    private RadioGroup radioGroupRole;
    private Button btnRegister;
    private FirebaseAuth mAuth;
    private DatabaseReference usersRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        usersRef = FirebaseDatabase.getInstance().getReference("Users");

        // Initialize views
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etShelterName = findViewById(R.id.etShelterName);
        layoutShelterName = findViewById(R.id.layoutShelterName);
        radioGroupRole = findViewById(R.id.radioGroupRole);
        btnRegister = findViewById(R.id.btnRegister);

        // Show/hide shelter name based on role selection
        radioGroupRole.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.radioShelter) {
                layoutShelterName.setVisibility(View.VISIBLE);
            } else {
                layoutShelterName.setVisibility(View.GONE);
            }
        });

        // Register button click
        btnRegister.setOnClickListener(v -> registerUser());
    }

    private void registerUser() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String shelterName = etShelterName.getText().toString().trim();

        // Determine selected role - make it final
        final String role; // ✅ FIXED: Make it final
        if (radioGroupRole.getCheckedRadioButtonId() == R.id.radioShelter) {
            role = "shelter";
        } else {
            role = "adopter";
        }

        // Validation
        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 6) {
            Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
            return;
        }

        if (role.equals("shelter") && shelterName.isEmpty()) {
            Toast.makeText(this, "Please enter shelter name", Toast.LENGTH_SHORT).show();
            return;
        }

        // Show loading
        btnRegister.setEnabled(false);
        btnRegister.setText("Creating Account...");

        // Create user in Firebase Auth
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        // User created in Auth, now save to Database
                        String uid = mAuth.getCurrentUser().getUid();

                        // ✅ FIXED: Pass the final variables to the method
                        saveUserToDatabase(uid, email, role, shelterName);
                    } else {
                        Toast.makeText(RegisterActivity.this, "Registration failed: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                        btnRegister.setEnabled(true);
                        btnRegister.setText("Register");
                    }
                });
    }

    private void saveUserToDatabase(String uid, String email, String role, String shelterName) {
        User user = new User(uid, email, role, shelterName);

        usersRef.child(uid).setValue(user)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(RegisterActivity.this, "Registration successful!", Toast.LENGTH_SHORT).show();

                    // Auto-login and go to MainActivity
                    startActivity(new Intent(RegisterActivity.this, MainActivity.class));
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(RegisterActivity.this, "Failed to save user data: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    btnRegister.setEnabled(true);
                    btnRegister.setText("Register");
                });
    }

    // Handle login click - if user wants to go back to login
    public void onLoginClick(View view) {
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}