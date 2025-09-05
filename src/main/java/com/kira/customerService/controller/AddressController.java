package com.kira.customerService.controller;


import com.kira.customerService.data.dto.AddressDto;
import com.kira.customerService.service.IAddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/profile")
public class AddressController {

    @Autowired
    private IAddressService iAddressService;

    @PostMapping("/address/add")
    public ResponseEntity<AddressDto> addAddress(
            @RequestHeader("Authorization") String token,
            @RequestBody AddressDto dto) {
        return ResponseEntity.ok(iAddressService.addAddress(token, dto));
    }

    @GetMapping("/address/all")
    public ResponseEntity<List<AddressDto>> getAllAddresses(
            @RequestHeader("Authorization") String token) {
        return ResponseEntity.ok(iAddressService.getAllAddresses(token));
    }
}
