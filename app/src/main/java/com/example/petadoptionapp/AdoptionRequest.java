package com.example.petadoptionapp;

public class AdoptionRequest {
    private String requestId;
    private String petId;
    private String petName;
    private String adopterUid;
    private String adopterName;
    private String adopterEmail;
    private String shelterUid;
    private String shelterName;
    private String status; // pending, approved, rejected
    private long timestamp;
    private String message;

    // Constructors
    public AdoptionRequest() {
        // Default constructor for Firebase
    }

    public AdoptionRequest(String requestId, String petId, String petName, String adopterUid,
                           String adopterName, String adopterEmail, String shelterUid,
                           String shelterName, String message) {
        this.requestId = requestId;
        this.petId = petId;
        this.petName = petName;
        this.adopterUid = adopterUid;
        this.adopterName = adopterName;
        this.adopterEmail = adopterEmail;
        this.shelterUid = shelterUid;
        this.shelterName = shelterName;
        this.status = "pending";
        this.timestamp = System.currentTimeMillis();
        this.message = message;
    }

    // Getters and Setters
    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }

    public String getPetId() { return petId; }
    public void setPetId(String petId) { this.petId = petId; }

    public String getPetName() { return petName; }
    public void setPetName(String petName) { this.petName = petName; }

    public String getAdopterUid() { return adopterUid; }
    public void setAdopterUid(String adopterUid) { this.adopterUid = adopterUid; }

    public String getAdopterName() { return adopterName; }
    public void setAdopterName(String adopterName) { this.adopterName = adopterName; }

    public String getAdopterEmail() { return adopterEmail; }
    public void setAdopterEmail(String adopterEmail) { this.adopterEmail = adopterEmail; }

    public String getShelterUid() { return shelterUid; }
    public void setShelterUid(String shelterUid) { this.shelterUid = shelterUid; }

    public String getShelterName() { return shelterName; }
    public void setShelterName(String shelterName) { this.shelterName = shelterName; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}