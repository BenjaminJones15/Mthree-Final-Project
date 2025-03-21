package com.example.restaurant.controller;

import com.example.restaurant.dao.ClientDao;
import com.example.restaurant.dao.ReservationDao;
import com.example.restaurant.model.reservation;
import com.example.restaurant.model.restaurantClient;
import com.example.restaurant.service.ClientService;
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

    @Autowired
    private ReservationDao reservationDao;

    @Autowired
    private ClientService clientService;

    @PostMapping("/signup")
    public ResponseEntity<String> signup(@RequestBody Map<String, String> request) {
        String clientName = request.get("clientName");
        String email = request.get("email");
        String password = request.get("password");

        String response = clientService.registerClient(email, password, clientName);
        if(response.equals("Email Already Exists")) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        String password = request.get("password");

        String response = clientService.authenticateClient(email, password);
        if(response.equals("Email not found") || response.equals("Wrong password")) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        }

        return ResponseEntity.ok(response);
    }

    @GetMapping("/client/{id}")
    public ResponseEntity<restaurantClient> getClientById(@PathVariable("clientId") Integer id) {
        Optional<restaurantClient> existingClient = clientDao.findById(id);
        if(existingClient.isPresent()){
            restaurantClient client = existingClient.get();
            return ResponseEntity.status(HttpStatus.OK).body(client);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    //@(some form of) Mapping("/menu")

    @PostMapping("/reservation")
    public ResponseEntity<String> addReservation(@RequestBody reservation res){
        reservationDao.save(res);
        return  ResponseEntity.status(HttpStatus.CREATED).body("New reservation added!");
    }

    @GetMapping("/reservation/last")
    public ResponseEntity<reservation> confirmReservation(){
        reservation res = getLastReservation();
        return ResponseEntity.ok(res);
    }

    @DeleteMapping("/reservation/{id}")
    public ResponseEntity<Void> updateReservation(@PathVariable("id") Integer id){
        reservationDao.deleteById(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    public reservation getLastReservation(){
        return reservationDao.findTopByOrderByReservationIdDesc().orElseThrow(() -> new RuntimeException("No users found"));
    }

}
