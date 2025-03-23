package com.example.restaurant.service;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.restaurant.dao.ClientDao;
import com.example.restaurant.model.restaurantClient;

@Service
public class ClientServiceImpl implements ClientService {
    @Autowired
    private ClientDao clientDao;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Override
    public String registerClient(String clientName, String email, String clientPassword) {

        if(clientDao.findByEmail(email).isPresent()) {
            return "Email Already Exists";
        }

        String encodedPassword = encoder.encode(clientPassword);

        restaurantClient newClient = new restaurantClient();

        newClient.setClientName(clientName);
        newClient.setEmail(email);
        newClient.setClientPassword(encodedPassword);

        clientDao.save(newClient);
        return "Client Registered Successfully";
    }

    @Override
    public String authenticateClient(String email, String clientPassword) {
        Optional<restaurantClient> clientOptional = clientDao.findByEmail(email);
        if(clientOptional.isEmpty()) {
            return "Email not found";
        }
        restaurantClient client = clientOptional.get();
        
        if(!encoder.matches(clientPassword, client.getClientPassword())) {
            return "Wrong password";
        }
        return "Login successful";
    }
}
