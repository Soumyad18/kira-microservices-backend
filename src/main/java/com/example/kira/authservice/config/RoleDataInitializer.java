package com.example.kira.authservice.config;

import com.example.kira.authservice.data.db.model.RoleInfo;
import com.example.kira.authservice.data.db.repository.IRoleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

@Configuration
public class RoleDataInitializer {

    private static final Logger logger = LoggerFactory.getLogger(RoleDataInitializer.class);

    @Bean
    @Order(1)
    public CommandLineRunner initRoles(IRoleRepository IRoleRepository) {
        return args -> {
            // Initialize ADMIN role
            if (!IRoleRepository.existsByRoleName("ADMIN")) {
                RoleInfo adminRole = new RoleInfo("ADMIN", "Administrator role with full system access");
                IRoleRepository.save(adminRole);
                logger.info("ADMIN role initialized");
            }

            // Initialize VENDOR role
            if (!IRoleRepository.existsByRoleName("VENDOR")) {
                RoleInfo vendorRole = new RoleInfo("VENDOR", "Vendor role with product management access");
                IRoleRepository.save(vendorRole);
                logger.info("VENDOR role initialized");
            }

            // Initialize CUSTOMER role
            if (!IRoleRepository.existsByRoleName("CUSTOMER")) {
                RoleInfo customerRole = new RoleInfo("CUSTOMER", "Customer role with basic user access");
                IRoleRepository.save(customerRole);
                logger.info("CUSTOMER role initialized");
            }

            logger.info("All default roles initialized successfully");
        };
    }
}