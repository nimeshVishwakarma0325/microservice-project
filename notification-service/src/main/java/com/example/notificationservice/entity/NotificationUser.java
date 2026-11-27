package com.example.notificationservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Entity
@Table(name = "notification_user")
@AllArgsConstructor
@NoArgsConstructor
@Setter
public class NotificationUser {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @Column(unique = true, nullable = false)
        private Long userId;

        private String email;

        private String name;

        private String mobileNumber;



}
