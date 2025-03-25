package com.example.restaurant.dao;

import com.example.restaurant.model.OrdersItems;
import com.example.restaurant.model.item;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface OrdersItemsDao extends JpaRepository<OrdersItems, Integer> {
    @Query(value = "select i.itemId, i.itemName, i.itemPrice " +
            "from item i " +
            "join ordersitems oi on i.itemId = oi.itemId " +
            "join orders o on oi.orderId = o.orderId " +
            "where o.orderId = :orderId", nativeQuery = true)
    List<item> findItemsByOrderId(@Param("orderId") Integer orderId);
}
