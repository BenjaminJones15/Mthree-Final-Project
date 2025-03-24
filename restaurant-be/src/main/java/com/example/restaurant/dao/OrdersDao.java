package com.example.restaurant.dao;

import com.example.restaurant.model.orders;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrdersDao extends JpaRepository<orders, Integer> {
}
