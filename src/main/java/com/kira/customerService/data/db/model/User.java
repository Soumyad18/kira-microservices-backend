package com.kira.customerService.data.db.model;

import jakarta.persistence.*;
import jakarta.persistence.Entity;
import lombok.*;

@Entity
    @Table(name = "users")
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public class User {

        @Id
        @GeneratedValue(strategy = GenerationType.UUID)
        private String id;

        @Column(unique = true, nullable = false)
        private String email;   // use as username

        @Column(nullable = false)
        private String password;

        @Column(nullable = false)
        private String role = "ROLE_USER";  // default role

       @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
        private Customer customer;

    }


