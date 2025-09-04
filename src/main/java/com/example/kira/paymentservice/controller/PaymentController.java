package com.example.kira.paymentservice.controller;

import com.example.kira.paymentservice.data.dto.RefundRequestDto;
import com.example.kira.paymentservice.data.dto.RequestDto;
import com.example.kira.paymentservice.data.dto.ResponseDto;
import com.example.kira.paymentservice.data.dto.UpiValidationRequestDto;
import com.example.kira.paymentservice.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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

    @PostMapping("/status/{order_id}")
    public ResponseEntity<ResponseDto> getPaymentStatus(@RequestBody String razorpayPaymentId, @PathVariable String order_id) {
        return ResponseEntity.ok(new ResponseDto(false, paymentService.fetchPaymentStatus(razorpayPaymentId,order_id), "Payment Status Fetched"));
    }

    @GetMapping("/get-payment-by-payment-id/{payment_id}")
    public ResponseEntity<ResponseDto> getPaymentById(@PathVariable String payment_id) {
        return ResponseEntity.ok(new ResponseDto(false, paymentService.fetchPayment(payment_id), "Payment Fetched"));
    }
}
