package com.example.restaurant.model;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name="reservation")
public class reservation {
    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    @Column(name="reservationId")
    private Integer reservationId;

    @Column(name = "reservationDateTime", nullable = false)
    private LocalDateTime reservationDateTime;

    @Column(name = "tableId",  insertable = false, updatable = false)
    private Integer tableId;

    @Column(name = "clientId", insertable = false, updatable = false)
    private Integer clientId;

    @ManyToOne
    @JoinColumn(name = "tableId", nullable = false)
    private restaurantTables reservationTable;

    @ManyToOne
    @JoinColumn(name = "clientId", nullable = false)
    private restaurantClient reservationClient;

    public reservation() {}

    public reservation(Integer reservationId, LocalDateTime reservationDateTime, Integer tableId, Integer clientId) {
        this.reservationId = reservationId;
        this.reservationDateTime = reservationDateTime;
        this.tableId = tableId;
        this.clientId = clientId;
    }

    public Integer getReservationId() {
        return reservationId;
    }

    public void setReservationId(Integer reservationId) {
        this.reservationId = reservationId;
    }

    public LocalDateTime getReservationDateTime() {
        return reservationDateTime;
    }

    public void setReservationDateTime(LocalDateTime reservationDateTime) {
        this.reservationDateTime = reservationDateTime;
    }

    public restaurantTables getReservationTable() {
        return reservationTable;
    }

    public void setReservationTable(restaurantTables reservationTable) {
        this.reservationTable = reservationTable;
    }

    public restaurantClient getReservationClient() {
        return reservationClient;
    }

    public void setReservationClient(restaurantClient reservationClient) {
        this.reservationClient = reservationClient;
    }

}
