package com.example.petadoptionapp;

public class User {
    private String uid;
    private String email;
    private String role;
    private String shelterName;

    // Constructors
    public User() {
        // Default constructor required for Firebase
    }

    public User(String uid, String email, String role, String shelterName) {
        this.uid = uid;
        this.email = email;
        this.role = role;
        this.shelterName = shelterName;
    }

    // Getters and Setters
    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getShelterName() { return shelterName; }
    public void setShelterName(String shelterName) { this.shelterName = shelterName; }
}