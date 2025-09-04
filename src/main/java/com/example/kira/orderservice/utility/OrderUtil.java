package com.example.kira.orderservice.utility;

import com.example.kira.orderservice.data.dto.request.ItemDto;

import java.util.List;

public class OrderUtil {
    public static Double giveTotalAmount(List<ItemDto> itemDtoList){


        Double totalAmount = itemDtoList.stream()
                .mapToDouble(item -> item.getQuantity() * item.getUnitPrice())
                .sum();

        return totalAmount;
    }
}
