package com.example.petadoptionapp;

public class Pet {
    private String uid; // ✅ ADD THIS FIELD - Unique identifier for each pet
    private String name;
    private int age;
    private String type;
    private String breed;
    private String health;
    private String shelterId;
    private String ownerUid; // User who added the pet
    private boolean adopted; // 🔹 New field to track adoption status
    private String adopterUid; // 🔹 New field for user who adopted the pet

    // Empty constructor required for Firebase
    public Pet() { }

    // ✅ UPDATE THIS CONSTRUCTOR - Add uid parameter
    public Pet(String uid, String name, int age, String type, String breed, String health, String shelterId, String ownerUid) {
        this.uid = uid;
        this.name = name;
        this.age = age;
        this.type = type;
        this.breed = breed;
        this.health = health;
        this.shelterId = shelterId;
        this.ownerUid = ownerUid;
        this.adopted = false; // default
        this.adopterUid = null; // default
    }

    // ✅ ADD GETTER AND SETTER FOR UID
    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    // Your existing getters and setters...
    public String getName() { return name; }
    public int getAge() { return age; }
    public String getType() { return type; }
    public String getBreed() { return breed; }
    public String getHealth() { return health; }
    public String getShelterId() { return shelterId; }
    public String getOwnerUid() { return ownerUid; }
    public boolean isAdopted() { return adopted; }
    public String getAdopterUid() { return adopterUid; }

    public void setName(String name) { this.name = name; }
    public void setAge(int age) { this.age = age; }
    public void setType(String type) { this.type = type; }
    public void setBreed(String breed) { this.breed = breed; }
    public void setHealth(String health) { this.health = health; }
    public void setShelterId(String shelterId) { this.shelterId = shelterId; }
    public void setOwnerUid(String ownerUid) { this.ownerUid = ownerUid; }
    public void setAdopted(boolean adopted) { this.adopted = adopted; }
    public void setAdopterUid(String adopterUid) { this.adopterUid = adopterUid; }
}