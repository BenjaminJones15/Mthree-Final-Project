package com.example.restaurant.controller;

import com.example.restaurant.dao.ClientDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api")
@CrossOrigin
public class RestaurantController {

    @Autowired
    private ClientDao clientDao;

    //@PostMapping("/login")

    //@PostMapping("/signup")

    @GetMapping("/client/{id}")
    public ResponseEntity<Client> getClientById(@PathVariable("clientId") Integer id) {
        Optional<Client> existingClient = clientDao.findById(id);
        if(existingClient.isPresent()){
            Client client = existingClient.get();
            return ResponseEntity.status(HttpStatus.OK).body(client);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    //@(some form of) Mapping("/menu")

    @PostMapping("/reservation")
    public ResponseEntity<Void> addReservation(RequestBody Reservation reservation){
        reservationDao.save(reservation);
        return  ResponseEntity.status(HttpStatus.CREATED).body(reservation);
    }

    @GetMapping("/reservation/last)
    public ResponseEntity<Client> confirmReservation(){
        Reservation reservation = reservationDao.findTopByOrderByIdDesc();
        return ResponseEntity.ok(reservation);
    }

    @DeleteMapping("/reservation/{id}")
    public ResponseEntity<Void> updateReservation(@PathVariable("reservationId") Integer id){
        reservationDao.deleteById(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

}
