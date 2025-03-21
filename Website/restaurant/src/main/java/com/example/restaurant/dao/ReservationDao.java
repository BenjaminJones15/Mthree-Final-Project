package com.example.restaurant.dao;

import com.example.restaurant.model.reservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ReservationDao extends JpaRepository<reservation, Integer> {
    Optional<reservation> findTopByOrderByReservationIdDesc();
}
