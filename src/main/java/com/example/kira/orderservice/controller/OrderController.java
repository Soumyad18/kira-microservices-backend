package com.example.kira.orderservice.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.kira.orderservice.data.dto.OrderDTO;
import com.example.kira.orderservice.data.dto.OrderDisplayDTO;
import com.example.kira.orderservice.service.OrderService;
import com.example.kira.orderservice.util.LoggerUtil;
import org.apache.logging.log4j.Logger;

@RestController
@RequestMapping("api/v1/orderservice")
public class OrderController {

    private static final Logger log = LoggerUtil.getInstance().getLogger(OrderController.class);

    @Autowired
    OrderService orderService;

    @PostMapping("/createOrder")
    public ResponseEntity<OrderDisplayDTO> placeOrder(@RequestBody OrderDTO dto) {
        log.info("Received request to create order for customer {}", dto.getCustomerID());
        OrderDisplayDTO dt = orderService.createOrder(dto);
        return new ResponseEntity<>(dt, HttpStatus.OK);
    }

    @GetMapping("/fetchId/{orderId}")
    public ResponseEntity<OrderDisplayDTO> getByOrderId(@PathVariable String orderId) {
        log.info("Received request to fetch order by ID {}", orderId);
        OrderDisplayDTO od = orderService.getByOrderId(orderId);
        return new ResponseEntity<>(od, HttpStatus.OK);
    }

    @PostMapping("/updateStatus/{orderId}")
    public ResponseEntity<OrderDisplayDTO> changeStatus(@PathVariable String orderId) {
        log.info("Received request to update order status for ID {}", orderId);
        return new ResponseEntity<>(orderService.updateStatus(orderId), HttpStatus.OK);
    }
}
