package com.example.restaurant.dao;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.example.restaurant.model.reservation;

public interface ReservationDao extends JpaRepository<reservation, Integer> {

    @Query(value = """
    SELECT r.*
    FROM restaurantclient rc
    JOIN reservation r ON rc.clientId = r.clientId
    WHERE rc.email = ?
    ORDER BY r.reservationId DESC
    LIMIT 1
    """, nativeQuery = true)
    Optional<reservation> findLatestReservationByEmail(String email);
}
