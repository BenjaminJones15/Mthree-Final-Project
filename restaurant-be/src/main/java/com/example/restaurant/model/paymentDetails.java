package com.example.restaurant.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "paymentDetails")
public class paymentDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "paymentId")
    private Integer paymentId;

    @Column(name = "clientId", insertable = false, updatable = false)
    private Integer clientId;

    @Column(name = "paypalTransactionId", length = 255)
    private String paypalTransactionId;

    @Column(name = "amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(name = "paymentDate")
    private LocalDateTime paymentDate;

    @Column(name = "orderId", insertable = false, updatable = false)
    private Integer orderId;

    @Column(name = "payerEmail", length = 255)
    private String payerEmail;

    @OneToOne
    @JoinColumn(name = "orderId", referencedColumnName = "orderId", unique = true)
    @JsonIgnore
    private orders paymentdetailsOrder;

    @ManyToOne
    @JoinColumn(name = "clientId", nullable = false)
    private restaurantClient paymentdetailsClient;

    public paymentDetails() {
    }

    public paymentDetails(Integer clientId, String paypalTransactionId, BigDecimal amount, LocalDateTime paymentDate,
        Integer orderId, String payerEmail, orders paymentdetailsOrder, restaurantClient paymentdetailsClient) {
        this.clientId = clientId;
        this.paypalTransactionId = paypalTransactionId;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.orderId = orderId;
        this.payerEmail = payerEmail;
        this.paymentdetailsOrder = paymentdetailsOrder;
        this.paymentdetailsClient = paymentdetailsClient;
    }

    public Integer getPaymentId() {
        return paymentId;
    }

    public Integer getClientId() {
        return clientId;
    }

    public void setClientId(Integer clientId) {
        this.clientId = clientId;
    }

    public String getPaypalTransactionId() {
        return paypalTransactionId;
    }

    public void setPaypalTransactionId(String paypalTransactionId) {
        this.paypalTransactionId = paypalTransactionId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(LocalDateTime paymentDate) {
        this.paymentDate = paymentDate;
    }

    public Integer getOrderId() {
        return orderId;
    }

    public void setOrderId(Integer orderId) {
        this.orderId = orderId;
    }

    public String getPayerEmail() {
        return payerEmail;
    }

    public void setPayerEmail(String payerEmail) {
        this.payerEmail = payerEmail;
    }

    public orders getPaymentdetailsOrder() {
        return paymentdetailsOrder;
    }

    public void setPaymentdetailsOrder(orders paymentdetailsOrder) {
        this.paymentdetailsOrder = paymentdetailsOrder;
    }

    public restaurantClient getPaymentdetailsClient() {
        return paymentdetailsClient;
    }

    public void setPaymentdetailsClient(restaurantClient paymentdetailsClient) {
        this.paymentdetailsClient = paymentdetailsClient;
    }
}
