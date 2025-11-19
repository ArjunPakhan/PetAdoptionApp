package com.example.petadoptionapp;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;

import java.util.List;

public class PetAdapter extends RecyclerView.Adapter<PetAdapter.PetViewHolder> {

    private List<Pet> petList;

    public PetAdapter(List<Pet> petList) {
        this.petList = petList;
    }

    @NonNull
    @Override
    public PetViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_pet_card, parent, false);
        return new PetViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PetViewHolder holder, int position) {
        Pet pet = petList.get(position);
        holder.tvName.setText(pet.getName());
        holder.tvType.setText("Type: " + pet.getType());
        holder.tvBreed.setText("Breed: " + pet.getBreed());
        holder.tvAge.setText("Age: " + pet.getAge() + " years");
        holder.tvHealth.setText("Health: " + pet.getHealth());
        holder.tvShelter.setText("Shelter ID: " + pet.getShelterId());

        // 🔹 When you tap the pet card — open PetDetailsActivity
        // In PetAdapter.java - Add pet UID to Intent
        holder.cardView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), PetDetailsActivity.class);
            intent.putExtra("petName", pet.getName());
            intent.putExtra("petAge", pet.getAge());
            intent.putExtra("petType", pet.getType());
            intent.putExtra("petBreed", pet.getBreed());
            intent.putExtra("petHealth", pet.getHealth());
            intent.putExtra("petShelterId", pet.getShelterId());
            intent.putExtra("petOwnerUid", pet.getOwnerUid());
            // ✅ ADD THIS LINE - Pass pet UID
            intent.putExtra("petUid", pet.getUid());
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return petList.size();
    }

    public static class PetViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvType, tvBreed, tvAge, tvHealth, tvShelter;
        MaterialCardView cardView;

        public PetViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardPet);
            tvName = itemView.findViewById(R.id.tvPetName);
            tvType = itemView.findViewById(R.id.tvPetType);
            tvBreed = itemView.findViewById(R.id.tvPetBreed);
            tvAge = itemView.findViewById(R.id.tvPetAge);
            tvHealth = itemView.findViewById(R.id.tvPetHealth);
            tvShelter = itemView.findViewById(R.id.tvShelterId);
        }
    }

    public void updateList(List<Pet> updatedList) {
        this.petList = updatedList;
        notifyDataSetChanged();
    }
}