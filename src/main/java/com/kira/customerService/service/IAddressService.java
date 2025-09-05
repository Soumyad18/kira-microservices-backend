package com.kira.customerService.service;



import com.kira.customerService.data.dto.AddressDto;

import java.util.List;

public interface IAddressService {
    AddressDto addAddress(String token, AddressDto dto);

    List<AddressDto> getAllAddresses(String token);
}
