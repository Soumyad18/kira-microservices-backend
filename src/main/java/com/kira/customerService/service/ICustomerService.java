package com.kira.customerService.service;


import com.kira.customerService.data.dto.CustomerDto;

public interface ICustomerService {



     CustomerDto updateProfile(String token, CustomerDto dto);

     CustomerDto viewProfile(String token);
}
