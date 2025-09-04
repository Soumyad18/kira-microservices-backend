package com.example.kira.paymentservice.service;

import com.example.kira.paymentservice.data.dto.RefundRequestDto;
import com.example.kira.paymentservice.data.dto.RequestDto;
import com.razorpay.Payment;
import com.razorpay.Refund;

public interface IRazorpayService {
    String initiatePayment(RequestDto requestDto);
    Refund refund(RefundRequestDto request);
    Payment fetchPaymentStatus(String paymentId);
}
