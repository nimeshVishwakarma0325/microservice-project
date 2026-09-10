package com.example.orderservice.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Double totalPrice;

    @Column(nullable = false)
    private String status;

    @OneToMany(
            mappedBy = "order",
            cascade = CascadeType.ALL, // means operations performed on an Order can automatically be propagated to its OrderItems.
            orphanRemoval = true, //  If an OrderItem is removed from the items collection, Hibernate should delete that orphaned row from the database.
            fetch = FetchType.EAGER
    )
    @Builder.Default
    private List<OrderItem> items = new ArrayList<>();

}
