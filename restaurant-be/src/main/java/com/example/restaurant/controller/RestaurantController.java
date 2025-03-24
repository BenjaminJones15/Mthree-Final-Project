package com.example.restaurant.controller;

import java.time.LocalDateTime;
import java.util.*;

import com.example.restaurant.dao.ItemDao;
import com.example.restaurant.dao.OrdersDao;
import com.example.restaurant.dto.OrderRequestDto;
import com.example.restaurant.model.item;
import com.example.restaurant.model.orders;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
    private ClientService clientService;

    @Autowired
    private OrdersDao ordersDao;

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
    public ResponseEntity<?> login(@RequestBody Map<String, String> request) {
        try {
            String email = request.get("email");
            String password = request.get("clientPassword");

            restaurantClient client = clientService.authenticateClient(email, password);
            return ResponseEntity.ok(client);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
        }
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

    public reservation getLastReservation(){
        return reservationDao.findTopByOrderByReservationIdDesc().orElseThrow(() -> new RuntimeException("No users found"));
    }

    @GetMapping("/client/active/{id}")
    public ResponseEntity<?> getOrCreateActiveOrder(@PathVariable("id") Integer id){
        restaurantClient client = clientDao.findById(id).orElse(null);
        if(client == null) return ResponseEntity.badRequest().body("Client not found");

        //get last order if its open
        List<orders> allOrders = ordersDao.findByOrdersClient_id(client.getId());
        for(orders order : allOrders){
            if(order.getPaymentDetails() == null){
                return ResponseEntity.ok(order);
            }
        }
        //create new order

        orders newOrder = new orders();
        newOrder.setOrdersClient(client);
        newOrder.setOrderDateTime(LocalDateTime.now());
        newOrder.setCurrentItems(new HashSet<>());
        orders saved = ordersDao.save(newOrder);
        return ResponseEntity.ok(saved);

    }

    @PostMapping("/{orderid}/additem/{itemid}")
    public ResponseEntity<?> addItemToOrder(@PathVariable("orderid") Integer orderid, @PathVariable("itemid") Integer itemid){
        orders order = ordersDao.findById(orderid).orElse(null);
        item itemToAdd = itemDao.findById(itemid).orElse(null);
        if(order == null || itemToAdd == null) return ResponseEntity.badRequest().body("Order or item not found");

        order.getCurrentItems().add(itemToAdd);
        orders updatedOrder = ordersDao.save(order);
        return ResponseEntity.ok(updatedOrder);
    }

    @GetMapping("/orders/{clientId}")
    public ResponseEntity<List<orders>> getOrdersByClient(@PathVariable("clientId") Integer clientId) {
        List<orders> ordersList = ordersDao.findByOrdersClient_id(clientId);
        return ResponseEntity.ok(ordersList);
    }
}
