package com.kira.customerService.service.impl;



import com.kira.customerService.data.db.model.Customer;
import com.kira.customerService.data.db.model.User;
import com.kira.customerService.data.db.repository.CustomerRepository;
import com.kira.customerService.data.db.repository.UserRepository;
import com.kira.customerService.data.dto.CustomerDto;
import com.kira.customerService.service.ICustomerService;
import com.kira.customerService.util.JwtUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.Base64;

@Service
public class CustomerServiceImpl implements ICustomerService {

    @Autowired
    CustomerRepository customerRepository;
    @Autowired
    JwtUtil jwtUtil;
    @Autowired
    UserRepository userRepository;


    @Override
    public CustomerDto updateProfile(String token, CustomerDto dto) {
        String extractedToken = token.substring(7);
        String email = jwtUtil.extractUsername(extractedToken);
        String role  = jwtUtil.extractRole(extractedToken);

        // 1. Fetch user
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 2. Fetch or create customer
        Customer customer = customerRepository.findById(user.getId())
                .orElseGet(() -> {
                    Customer c = new Customer();
                    c.setUser(user);   // @MapsId handles uuid
                    return c;
                });

        // 3. Update fields

        customer.setEmail(email);
        customer.setRole(role);
        customer.setFirstname(dto.getFirstname());
        customer.setLastname(dto.getLastname());
        customer.setPhoneNo(dto.getPhoneNo());

        if (dto.getProfileImage() != null && !dto.getProfileImage().isEmpty()) {
            try {
                customer.setProfileImage(dto.getProfileImage().getBytes());
            } catch (IOException e) {
                throw new RuntimeException("Error processing image", e);
            }
        }

        // 4. Save
        Customer updated = customerRepository.save(customer);

        // 5. Map back to DTO
        CustomerDto customerDto = new CustomerDto();
        BeanUtils.copyProperties(updated, customerDto);

        if (updated.getProfileImage() != null) {
            String base64Image = Base64.getEncoder().encodeToString(updated.getProfileImage());
            customerDto.setResponseProfile(base64Image);
        }

        return customerDto;
    }


    @Override
    public CustomerDto viewProfile(String token) {
        String extractedToken = token.substring(7);
        String email = jwtUtil.extractUsername(extractedToken);

        Customer customer = customerRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Profile not found"));

        CustomerDto dto = new CustomerDto();
        BeanUtils.copyProperties(customer, dto);

        if (customer.getProfileImage() != null) {
            dto.setResponseProfile(
                    Base64.getEncoder().encodeToString(customer.getProfileImage())
            );
        }

        return dto;
    }

}




