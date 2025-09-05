package com.kira.customerService.service.impl;


import com.kira.customerService.data.db.model.Address;
import com.kira.customerService.data.db.model.Customer;
import com.kira.customerService.data.db.repository.AddressRepository;
import com.kira.customerService.data.db.repository.CustomerRepository;
import com.kira.customerService.data.dto.AddressDto;
import com.kira.customerService.service.IAddressService;
import com.kira.customerService.util.JwtUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class AddressServiceImpl implements IAddressService {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private AddressRepository addressRepository;

    @Autowired
    private JwtUtil jwtUtil;


    public AddressDto addAddress(String token, AddressDto dto) {
        String extractedToken = token.substring(7);
        String email = jwtUtil.extractUsername(extractedToken);

        Customer customer = customerRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        Address address = Address.builder()
                .street(dto.getStreet())
                .city(dto.getCity())
                .state(dto.getState())
                .country(dto.getCountry())
                .zipCode(dto.getZipCode())
                .customer(customer) // set relation
                .build();

        Address saved = addressRepository.save(address);

        AddressDto response = new AddressDto();
        BeanUtils.copyProperties(saved, response);
        return response;
    }


    public List<AddressDto> getAllAddresses(String token) {
        String extractedToken = token.substring(7);
        String email = jwtUtil.extractUsername(extractedToken);

        Customer customer = customerRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        List<Address> addresses = addressRepository.findByCustomer(customer);


        List<AddressDto> addressDtos = new ArrayList<>();
        for (Address address : addresses) {
            AddressDto dto = new AddressDto();

            BeanUtils.copyProperties(address,dto);
            addressDtos.add(dto);
        }

        return addressDtos;




    }
}
