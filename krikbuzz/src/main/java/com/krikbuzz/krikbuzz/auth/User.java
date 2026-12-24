package com.krikbuzz.krikbuzz.auth;

import jakarta.persistence.*;

@Entity
    @Table(name = "users")
    public class User {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        public Long id;
        @Column(unique = true, nullable = false)
        public String email;
        public String name;
        public String passwordHash;
        public String role = "FAN";
    }

