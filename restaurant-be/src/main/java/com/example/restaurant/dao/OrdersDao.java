package com.example.restaurant.dao;

import com.example.restaurant.model.orders;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrdersDao extends JpaRepository<orders, Integer> {
    List<orders>findByOrdersClient_id(Integer clientId);

}
