package com.example.restaurant.controller;

import com.example.restaurant.dao.ClientDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@CrossOrigin
public class RestaurantController {

    @Autowired
    private ClientDao dao;

}
