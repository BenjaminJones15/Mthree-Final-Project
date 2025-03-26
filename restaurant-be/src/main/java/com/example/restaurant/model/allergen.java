package com.example.restaurant.model;

import java.util.Set;

import com.fasterxml.jackson.annotation.JsonBackReference;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;

@Entity
@Table(name="allergen")
public class allergen{
    @Id
    @GeneratedValue(strategy= jakarta.persistence.GenerationType.IDENTITY)
    @Column(name="allergenId")
    private Integer allergenId;

    @Column(name = "allergenName", nullable = false)
    private String allergenName;

    @ManyToMany
    @JoinTable(
        name = "itemallergen",
        joinColumns = {@JoinColumn(name = "allergenId")},
    inverseJoinColumns = {@JoinColumn(name = "itemId")}
    )
    @JsonBackReference
    private Set<item> myItems;

    public allergen() {}

    public allergen(Set<item> myItems){
        this.myItems = myItems;
    }

    public Integer getAllergenId() {
        return allergenId;
    }

    public void setAllergenId(Integer allergenId) {
        this.allergenId = allergenId;
    }

    public String getAllergenName() {
        return allergenName;
    }

    public void setAllergenName(String allergenName) {
        this.allergenName = allergenName;
    }

    public Set<item> getMyItems() {
        return myItems;
    }

    public void setMyItems(Set<item> myItems) {
        this.myItems = myItems;
    }

}