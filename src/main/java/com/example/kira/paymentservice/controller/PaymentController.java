package com.example.kira.paymentservice.controller;

import com.example.kira.paymentservice.data.dto.RefundRequestDto;
import com.example.kira.paymentservice.data.dto.RequestDto;
import com.example.kira.paymentservice.data.dto.ResponseDto;
import com.example.kira.paymentservice.data.dto.UpiValidationRequestDto;
import com.example.kira.paymentservice.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController("/api/v1/payment")
public class PaymentController {
    PaymentService paymentService;

    public PaymentController(@Autowired PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/initiate")
    public ResponseEntity<ResponseDto> initiatePayment(@RequestBody RequestDto requestDto) {
        return ResponseEntity.ok(new ResponseDto(false, paymentService.initiatePayment(requestDto), "Payment Initiated"));
    }

    @PostMapping("/refund")
    public ResponseEntity<ResponseDto> refundPayment(@RequestBody RefundRequestDto requestDto) {
        return ResponseEntity.ok(new ResponseDto(false, paymentService.refund(requestDto), "Payment Refunded"));
    }

    @PostMapping("/status")
    public ResponseEntity<ResponseDto> getPaymentStatus(@RequestBody String paymentId) {
        return ResponseEntity.ok(new ResponseDto(false, paymentService.fetchPaymentStatus(paymentId), "Payment Status Fetched"));
    }

    @PostMapping("/validate-upi")
    public ResponseEntity<ResponseDto> validateUpi(@RequestBody UpiValidationRequestDto requestDto) {
        return ResponseEntity.ok(new ResponseDto(false, paymentService.validateUpi(requestDto), "Upi Validated"));
    }
}
