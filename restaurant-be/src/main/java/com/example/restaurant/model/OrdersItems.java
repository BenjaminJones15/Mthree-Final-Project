package com.example.restaurant.model;

import jakarta.persistence.*;

@Entity
@Table(name = "ordersitems")
public class OrdersItems {
    @Id
    private Integer ordersItemsId;

    @ManyToOne
    @JoinColumn(name = "orderId")
    private orders Order;

    @ManyToOne
    @JoinColumn(name = "itemId")
    private item Item;

    public OrdersItems(){}

    public OrdersItems(orders order, item item) {
        Order = order;
        Item = item;
    }

    public orders getOrder() {
        return Order;
    }

    public void setOrder(orders order) {
        Order = order;
    }

    public item getItem() {
        return Item;
    }

    public void setItem(item item) {
        Item = item;
    }
}
