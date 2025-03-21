package com.example.restaurant.dao;

import com.example.restaurant.model.restaurantClient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClientDao extends JpaRepository<restaurantClient, Integer> {
    //Optional<restaurantClient> findTopByOrderByIdDesc();
    Optional<restaurantClient> findByEmail(String email);
}
