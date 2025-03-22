package com.example.restaurant.service;


public interface ClientService {


    String registerClient(String clientName, String email, String password);
    String authenticateClient(String email, String password);

}
