package com.example.kira.paymentservice.service;

import com.example.kira.paymentservice.data.dto.RefundRequestDto;
import com.example.kira.paymentservice.data.dto.RequestDto;
import com.example.kira.paymentservice.data.dto.ViewPaymentDto;
import org.springframework.core.io.FileSystemResource;

public interface IPaymentService {
    String initiatePayment(RequestDto requestDto);
    ViewPaymentDto refund(RefundRequestDto request);
    ViewPaymentDto fetchPaymentStatus(String razorpayPaymentId, String order_id, String customer_id);
    ViewPaymentDto fetchPayment(String paymentId);
    FileSystemResource fetchInvoice(String paymentId);
}
