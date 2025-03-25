package com.example.restaurant.dao;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.example.restaurant.model.reservation;

public interface ReservationDao extends JpaRepository<reservation, Integer> {

    @Query(value = """
    SELECT *
    FROM reservation
    WHERE clientId = ?
    ORDER BY reservationId DESC
    LIMIT 1
    """, nativeQuery = true)
    Optional<reservation> findLatestReservationById(Integer clientId);

    @Query(value = """
    SELECT *
    FROM reservation
    WHERE clientId = ?
    ORDER BY reservationDateTime ASC
    """, nativeQuery = true)
    Optional<List<reservation>> findAllReservationsById(Integer clientId);

    @Query(value = """
    SELECT *
    FROM reservation
    WHERE tableId = ? and reservationDateTime = ?
    """, nativeQuery = true)
    Optional<reservation> findReservationByTableDate(Integer tableId, LocalDateTime datetime);

}
