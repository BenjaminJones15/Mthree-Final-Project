package com.example.restaurant.dao;

import com.example.restaurant.model.item;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemDao extends JpaRepository<item, Integer> {
}
