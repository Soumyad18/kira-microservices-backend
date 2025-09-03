package com.example.kira.paymentservice.controller;

import com.example.kira.paymentservice.data.dto.RequestDto;
import com.example.kira.paymentservice.data.dto.ResponseDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController("/api/v1/payment")
public class PaymentController {
    @PostMapping("/initiate")
    public ResponseEntity<ResponseDto> initiatePayment(@RequestBody RequestDto requestDto) {
        return ResponseEntity.ok(new ResponseDto(false, null, "Payment Initiated"));
    }
}
