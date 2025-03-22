package com.example.restaurant.service;

import com.example.restaurant.dao.ClientDao;
import com.example.restaurant.model.restaurantClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class ClientServiceImpl implements ClientService {
    @Autowired
    private ClientDao clientDao;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    @Override
    public String registerClient(String clientName, String email, String password) {

        if(clientDao.findByEmail(email).isPresent()) {
            return "Email Already Exists";
        }

        String encodedPassword = encoder.encode(password);

        restaurantClient newClient = new restaurantClient(0,clientName, email, encodedPassword, false);
        clientDao.save(newClient);
        return "Client Registered Successfully";
    }

    @Override
    public String authenticateClient(String email, String password) {
        Optional<restaurantClient> clientOptional = clientDao.findByEmail(email);
        if(clientOptional.isEmpty()) {
            return "Email not found";
        }
        restaurantClient client = clientOptional.get();
        if(!encoder.matches(password, client.getClientPassword())) {
            return "Wrong password";
        }
        return "Login successful";
    }
}
