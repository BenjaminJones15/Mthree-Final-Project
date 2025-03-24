package com.example.restaurant.service;


import com.example.restaurant.model.restaurantClient;

public interface ClientService {


    String registerClient(String clientName, String email, String password);
    restaurantClient authenticateClient(String email, String password);

}
