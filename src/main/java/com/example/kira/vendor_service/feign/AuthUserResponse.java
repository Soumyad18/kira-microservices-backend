package com.example.kira.vendor_service.feign;

import com.example.kira.vendor_service.data.db.model.RoleType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthUserResponse {
    private UUID userId;
    private String email;
    private RoleType roleType;
}
