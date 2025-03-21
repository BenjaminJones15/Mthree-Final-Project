package com.example.restaurant.model;

import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name="restaurantTables")
public class restaurantTables {
    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    @Column(name="tableId")
    private Integer tableId;

    @Column(name = "seatNumber", nullable = false)
    private Integer seatNumber;

    @OneToMany(mappedBy = "reservationTable")
    private Set<reservation> tableReservation;

    public restaurantTables() {}

    public restaurantTables(Set<reservation> tableReservation){
        this.tableReservation = tableReservation;
    }

    public Integer getTableId() {
        return tableId;
    }

    public void setTableId(Integer tableId) {
        this.tableId = tableId;
    }

    public Integer getSeatNumber() {
        return seatNumber;
    }

    public void setSeatNumber(Integer seatNumber) {
        this.seatNumber = seatNumber;
    }

}
