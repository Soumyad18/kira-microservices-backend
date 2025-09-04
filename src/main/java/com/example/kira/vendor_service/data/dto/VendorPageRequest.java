package com.example.kira.vendor_service.data.dto;

import lombok.Data;
import org.springframework.data.domain.Sort;

@Data
public class VendorPageRequest {
    private int page = 0;
    private int size = 10;
    private String sortBy = "firstName";
    private Sort.Direction direction = Sort.Direction.ASC;
    private String search = "";
}
