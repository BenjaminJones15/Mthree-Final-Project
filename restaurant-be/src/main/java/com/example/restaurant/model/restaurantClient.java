package com.example.restaurant.model;

import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name="restaurantClient")
public class restaurantClient {
    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    @Column(name="clientId")
    private Integer id;

    @Column(name = "clientName", nullable = false)
    private String clientName;

    @Column(name = "email", nullable = false)
    private String email;

    @Column(name = "clientPassword", nullable = false)
    private String clientPassword;

    @Column(name = "isAdmin", nullable = false)
    private boolean isAdmin;

    @OneToMany(mappedBy = "reservationClient")
    private Set<reservation> clientReservation;

    @OneToMany(mappedBy = "ordersClient")
    @JsonIgnore
    private Set<orders> clientOrders;

    @OneToMany(mappedBy = "paymentdetailsClient")
    private Set<paymentDetails> clientPaymentDetails;

    public restaurantClient() {}

    public restaurantClient(Set<reservation> clientReservation, Set<orders> clientOrders, Set<paymentDetails> clientPaymentDetails){
        this.clientReservation = clientReservation;
        this.clientOrders = clientOrders;
        this.clientPaymentDetails = clientPaymentDetails;
    }

    public restaurantClient(Integer id, String clientName, String email, String clientPassword, boolean isAdmin) {
        this.id = id;
        this.clientName = clientName;
        this.email = email;
        this.clientPassword = clientPassword;
        this.isAdmin = isAdmin;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getClientName() {
        return clientName;
    }

    public void setClientName(String clientName) {
        this.clientName = clientName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getClientPassword() {
        return clientPassword;
    }

    public void setClientPassword(String clientPassword) {
        this.clientPassword = clientPassword;
    }

    public boolean getAdmin() {
        return isAdmin;
    }

    public void setAdmin(boolean isAdmin) {
        this.isAdmin = isAdmin;
    }

}
