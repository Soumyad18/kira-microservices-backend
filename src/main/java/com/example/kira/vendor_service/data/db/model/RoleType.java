package com.example.kira.vendor_service.data.db.model;
import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "role_types")
public class RoleType {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "role_name", unique = true, nullable = false)
    private String roleName;

    @Column(name = "description")
    private String description;

    @Column(name = "is_active")
    private Boolean isActive = true;
}