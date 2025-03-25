package com.example.restaurant.dao;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.example.restaurant.model.item;

public interface ItemDao extends JpaRepository<item, Integer> {

    @Query(value = """
    SELECT *
    FROM item
    WHERE itemName = ?
    """, nativeQuery = true)
    Optional<item> findItemByName(String itemName);

}
