package com.kira.customerService.controller;



import com.kira.customerService.data.dto.CustomerDto;
import com.kira.customerService.service.ICustomerService;
import com.kira.customerService.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/profile")
public class CustomerController {
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private ICustomerService iCustomerService;

    @PostMapping(value = "/update", consumes = {"multipart/form-data"})
    public ResponseEntity<CustomerDto> updateProfile(
            @RequestHeader("Authorization") String token,
            @ModelAttribute CustomerDto dto) {

        CustomerDto updatedCustomer = iCustomerService.updateProfile(token,dto);
        return ResponseEntity.ok(updatedCustomer);
    }

    @GetMapping("/view")
    public ResponseEntity<CustomerDto> viewProfile(
            @RequestHeader("Authorization") String token) {
        CustomerDto customer = iCustomerService.viewProfile(token);
        return ResponseEntity.ok(customer);
    }

    }
