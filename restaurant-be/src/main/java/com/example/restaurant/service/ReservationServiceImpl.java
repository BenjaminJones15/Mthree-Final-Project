package com.example.restaurant.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.restaurant.dao.ReservationDao;
import com.example.restaurant.model.reservation;
import com.example.restaurant.model.restaurantClient;
import com.example.restaurant.model.restaurantTables;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Service
public class ReservationServiceImpl implements ReservationService{

    @Autowired
    private ReservationDao reservationDao;

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public String createReservation(LocalDateTime reservationDateTime, Integer tableId, Integer clientId){

        if(reservationDao.findReservationByTableDate(tableId, reservationDateTime).isPresent()){
            return "Reservation already exists for that table and time/date";
        }

        reservation newReservation = new reservation();

        restaurantTables table = entityManager.find(restaurantTables.class, tableId);
        restaurantClient client = entityManager.find(restaurantClient.class, clientId);

        newReservation.setReservationDateTime(reservationDateTime);
        newReservation.setReservationTable(table);
        newReservation.setReservationClient(client);

        reservationDao.save(newReservation);
        return "Reservation successfully created";
    }

    @Override
    public String updateReservation(Integer reservationId, LocalDateTime reservationDateTime, Integer tableId) {
        
        String formattedDateTime = reservationDateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"));

        if(reservationDao.findReservationByTableDate(tableId, reservationDateTime).isPresent()){
            return "Reservation already exists for that table and time/date";
        }

        reservationDao.updateReservation(formattedDateTime, tableId, reservationId);
        return "Reservation successfully updated";
    }



}
