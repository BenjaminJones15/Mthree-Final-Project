package com.example.restaurant.model;

import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "restaurantClient")
public class restaurantClient {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "clientId")
    private Integer id;

    @Column(name = "clientName", nullable = false)
    private String clientName;

    @Column(name = "email", nullable = false)
    private String email;

    @Column(name = "clientPassword", nullable = false)
    private String password;

    @Column(name = "isAdmin", nullable = false)
    private boolean isAdmin;

    @OneToMany(mappedBy = "client")
    private Set<reservation> clientReservation;

    @OneToMany(mappedBy = "client")
    private Set<orders> clientOrders;

    @OneToMany(mappedBy = "client")
    private Set<paymentDetails> clientPaymentDetails;

    public restaurantClient() {
    }


    public restaurantClient(Integer id, String clientName, String email, String password, boolean isAdmin) {
        this.id = id;
        this.clientName = clientName;
        this.email = email;
        this.password = password;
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

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean getAdmin() {
        return isAdmin;
    }

    public void setAdmin(boolean isAdmin) {
        this.isAdmin = isAdmin;
    }

}
