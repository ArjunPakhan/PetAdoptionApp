package com.example.petadoptionapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class MyPetsFragment extends Fragment {

    private RecyclerView recyclerView;
    private PetAdapter adapter;
    private List<Pet> petList;
    private DatabaseReference petsRef;
    private String currentUserUid;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_my_pets, container, false);

        recyclerView = view.findViewById(R.id.recyclerMyPets);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        petList = new ArrayList<>();
        adapter = new PetAdapter(petList);
        recyclerView.setAdapter(adapter);

        petsRef = FirebaseDatabase.getInstance().getReference("Pets");
        currentUserUid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        loadUserPets();

        return view;
    }

    private void loadUserPets() {
        petsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                petList.clear();
                for (DataSnapshot postSnapshot : snapshot.getChildren()) {
                    Pet pet = postSnapshot.getValue(Pet.class);
                    if (pet != null && pet.getOwnerUid() != null &&
                            pet.getOwnerUid().equals(currentUserUid)) {
                        petList.add(pet);
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) { }
        });
    }
}
