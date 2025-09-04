package com.example.kira.authservice.data.db.repository;

import com.example.kira.authservice.data.db.model.RoleInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface IRoleRepository extends JpaRepository<RoleInfo, UUID> {

    Optional<RoleInfo> findByRoleName(String roleName);

    Boolean existsByRoleName(String roleName);
}