package com.example.restaurant.controller;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.example.restaurant.dao.ItemDao;
import com.example.restaurant.dao.OrdersItemsDao;
import com.example.restaurant.model.item;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.restaurant.dao.ClientDao;
import com.example.restaurant.dao.ReservationDao;
import com.example.restaurant.model.reservation;
import com.example.restaurant.model.restaurantClient;
import com.example.restaurant.service.ClientService;

@RestController
@RequestMapping("/api")
@CrossOrigin
public class RestaurantController {

    @Autowired
    private ClientDao clientDao;

    @Autowired
    private ReservationDao reservationDao;

    @Autowired
    private ItemDao itemDao;

    @Autowired
    private OrdersItemsDao ordersItemsDao;

    @Autowired
    private ClientService clientService;

    @PostMapping("/signup")
    public ResponseEntity<String> signup(@RequestBody Map<String, String> request) {
        String clientName = request.get("clientName");
        String email = request.get("email");
        String clientPassword = request.get("clientPassword");

        String response = clientService.registerClient(clientName, email, clientPassword);
        if(response.equals("Email Already Exists")) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        String clientPassword = request.get("clientPassword");

        String response = clientService.authenticateClient(email, clientPassword);
        if(response.equals("Email not found") || response.equals("Wrong password")) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        }

        return ResponseEntity.ok(response);
    }

    @GetMapping("/client/{id}")
    public ResponseEntity<restaurantClient> getClientById(@PathVariable("id") Integer id) {
        Optional<restaurantClient> existingClient = clientDao.findById(id);
        if(existingClient.isPresent()){
            restaurantClient client = existingClient.get();
            return ResponseEntity.status(HttpStatus.OK).body(client);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/menu")
    public ResponseEntity<List<item>> getAllItems(){
        List<item> itemList = itemDao.findAll();
        return ResponseEntity.status(HttpStatus.OK).body(itemList);
    }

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

    @PostMapping("/item")
    public ResponseEntity<String> createItem (@RequestBody item Item){
        itemDao.save(Item);
        return ResponseEntity.status(HttpStatus.CREATED).body("New item added!");
    }

    @DeleteMapping("/item/{id}")
    public ResponseEntity<Void> deleteItem(@PathVariable("id") Integer id){
        itemDao.deleteById(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PutMapping("/item/{id}")
    public ResponseEntity<item> updateItem(@PathVariable("id") Integer id, @RequestBody item Item){
        Optional<item> existingItem = itemDao.findById(id);
        if(existingItem.isPresent()){
            item oldItem = existingItem.get();
            oldItem.setItemName(Item.getItemName());
            oldItem.setItemPrice(Item.getItemPrice());

            item updatedItem = itemDao.save(oldItem);

            return new ResponseEntity<item>(updatedItem, HttpStatus.OK);
        } else {
            return new ResponseEntity<item>(HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/order/{id}")
    public ResponseEntity<List<item>> getItemByOrderId(@PathVariable("id") Integer orderId){
        List<item> itemList = ordersItemsDao.findItemsByOrderId(orderId);
        return ResponseEntity.status(HttpStatus.OK).body(itemList);
    }

    public reservation getLastReservation(){
        return reservationDao.findTopByOrderByReservationIdDesc().orElseThrow(() -> new RuntimeException("No users found"));
    }

}
