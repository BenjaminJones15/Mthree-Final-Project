package com.example.restaurant.model;

import java.time.LocalDateTime;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name="orders")
@JsonIgnoreProperties({"ordersClient", "paymentDetails"})
public class orders {
    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    @Column(name="orderId")
    private Integer orderId;

    @Column(name = "orderDateTime", nullable = false)
    private LocalDateTime orderDateTime;

    @Column(name = "clientId", insertable = false, updatable = false)
    private Integer clientId;

    @ManyToMany
    @JoinTable(
        name = "ordersitems",
        joinColumns = {@JoinColumn(name = "orderId")},
        inverseJoinColumns = {@JoinColumn(name = "itemId") } 
    )
    private Set<item> currentItems;

    @ManyToOne
    @JoinColumn(name = "clientId", nullable = false)
    private restaurantClient ordersClient;

    @OneToOne(mappedBy = "paymentdetailsOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private paymentDetails PaymentDetails;

    public orders() {}

    public orders(Set<item> currentItems, paymentDetails PaymentDetails){
        this.currentItems = currentItems;
        this.PaymentDetails = PaymentDetails;
    }

    public Integer getOrderId() {
        return orderId;
    }

    public void setOrderId(Integer orderId) {
        this.orderId = orderId;
    }

    public LocalDateTime getOrderDateTime() {
        return orderDateTime;
    }

    public void setOrderDateTime(LocalDateTime orderDateTime) {
        this.orderDateTime = orderDateTime;
    }

    public Integer getClientId() {
        return clientId;
    }

    public void setClientId(Integer clientId) {
        this.clientId = clientId;
    }

    public Set<item> getCurrentItems() {
        return currentItems;
    }

    public void setCurrentItems(Set<item> currentItems) {
        this.currentItems = currentItems;
    }

    public restaurantClient getOrdersClient() {
        return ordersClient;
    }

    public void setOrdersClient(restaurantClient ordersClient) {
        this.ordersClient = ordersClient;
    }

    public paymentDetails getPaymentDetails() {
        return PaymentDetails;
    }

    public void setPaymentDetails(paymentDetails paymentDetails) {
        PaymentDetails = paymentDetails;
    }
}
