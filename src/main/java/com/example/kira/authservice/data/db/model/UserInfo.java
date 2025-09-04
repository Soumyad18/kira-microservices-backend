package com.example.kira.authservice.data.db.model;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "user_info",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = "email", name = "uk_user_info_email")
        },
        indexes = {
                @Index(columnList = "email", name = "idx_user_info_email"),
                @Index(columnList = "is_active", name = "idx_user_info_is_active")
        })
public class UserInfo extends BaseEntity {

    @Column(name = "email", nullable = false, length = 100)
    private String email;

    @Column(name = "password", nullable = false, length = 255)
    private String password;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = false;

    @ManyToMany(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(name = "user_role",
            joinColumns = @JoinColumn(name = "user_id",
                    referencedColumnName = "id",
                    foreignKey = @ForeignKey(name = "fk_user_role_user_id")),
            inverseJoinColumns = @JoinColumn(name = "role_id",
                    referencedColumnName = "id",
                    foreignKey = @ForeignKey(name = "fk_user_role_role_id")),
            uniqueConstraints = {
                    @UniqueConstraint(columnNames = {"user_id", "role_id"},
                            name = "uk_user_role_user_id_role_id")
            })
    private Set<RoleInfo> roles = new HashSet<>();

    // Constructors
    public UserInfo() {
    }

    public UserInfo(String email, String password) {
        this.email = email;
        this.password = password;
        this.isActive = true;
    }

    // Getters and Setters
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Set<RoleInfo> getRoles() {
        return roles;
    }

    public void setRoles(Set<RoleInfo> roles) {
        this.roles = roles;
    }

    @Override
    public String toString() {
        return "UserInfo{" +
                "id=" + getId() +
                ", email='" + email + '\'' +
                ", isActive=" + isActive +
                '}';
    }
}