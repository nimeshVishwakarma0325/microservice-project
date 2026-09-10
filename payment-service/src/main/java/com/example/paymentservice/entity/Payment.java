package com.example.paymentservice.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@Table(name = "payments")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long orderId;

    private Long userId;

    private Double amount;

    private String status;

    public Payment(
            Long orderId,
            Long userId,
            Double amount,
            String status) {

        this.orderId = orderId;
        this.userId = userId;
        this.amount = amount;
        this.status = status;
    }
}