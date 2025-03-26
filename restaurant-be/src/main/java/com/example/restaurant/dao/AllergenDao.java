package com.example.restaurant.dao;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.example.restaurant.model.allergen;


public interface AllergenDao extends JpaRepository<allergen, Integer> {

    //gets allergen by name
    @Query(value = """
        SELECT *
        FROM allergen
        WHERE allergenName = ?
        """, nativeQuery = true)
    Optional<allergen> findByAllergenName(String allergenName);
    
}

