package com.example.kira.paymentservice.service;

import com.example.kira.paymentservice.data.dto.RefundRequestDto;
import com.example.kira.paymentservice.data.dto.RequestDto;
import com.example.kira.paymentservice.data.dto.UpiValidationRequestDto;
import com.example.kira.paymentservice.data.dto.ViewPaymentDto;

public interface PaymentService {
    String initiatePayment(RequestDto requestDto);
    ViewPaymentDto refund(RefundRequestDto request);
    ViewPaymentDto fetchPaymentStatus(String razorpayPaymentId, String order_id);
    ViewPaymentDto fetchPayment(String paymentId);
}
