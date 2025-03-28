package com.example.restaurant.service;

import java.time.LocalDateTime;

public interface ReservationService {

        String createReservation(LocalDateTime reservationDateTime, Integer tableId, Integer clientId);
        String updateReservation(Integer reservationId, LocalDateTime reservationDateTime, Integer tableId);

}
