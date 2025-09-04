package com.example.kira.authservice.data.db.repository;

import com.example.kira.authservice.data.db.model.UserInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;
import java.util.Optional;

@Repository
public interface IUserRepository extends JpaRepository<UserInfo, UUID> {
    Boolean existsByEmail(String email);
    Optional<UserInfo> findByEmail(String email);

    @Modifying
    @Query("UPDATE UserInfo u SET u.isActive = true WHERE u.id = :userId")
    int activateUser(@Param("userId") UUID userId);

    @Modifying
    @Query("UPDATE UserInfo u SET u.isActive = true WHERE u.email = :email")
    int activateUserByEmail(@Param("email") String email);

}