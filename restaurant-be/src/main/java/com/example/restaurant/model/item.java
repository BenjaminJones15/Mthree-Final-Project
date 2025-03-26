package com.example.restaurant.model;

import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;

@Entity
@Table(name="item")
public class item {
    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    @Column(name="itemId")
    private Integer itemId;

    @Column(name = "itemName", nullable = false)
    private String itemName;

    @Column(name = "itemPrice", nullable = false)
    private double itemPrice;

    @ManyToMany(mappedBy = "currentItems")
    @JsonIgnore
    private Set<orders> currentOrders;

    @ManyToMany(mappedBy = "myItems")
    @JsonManagedReference
    private Set<allergen> currentAllergen;

    public item() {}

    public item(Set<orders> currentOrders, Set<allergen> myAllergen){
        this.currentOrders = currentOrders;
        this.currentAllergen = myAllergen;
    }

    public Integer getItemId() {
        return itemId;
    }

    public void setItemId(Integer itemId) {
        this.itemId = itemId;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public double getItemPrice() {
        return itemPrice;
    }

    public void setItemPrice(double itemPrice) {
        this.itemPrice = itemPrice;
    }

    public Set<allergen> getCurrentAllergen() {
        return currentAllergen;
    }

    public void setCurrentAllergen(Set<allergen> currentAllergen) {
        this.currentAllergen = currentAllergen;
    }

}
