package com.example.kira.paymentservice.data.dao;

import com.example.kira.paymentservice.data.dto.ViewPaymentDto;
import com.razorpay.Payment;

public interface PaymentDao {
    ViewPaymentDto save(Payment payment);
    ViewPaymentDto getByPaymentId(String paymentId);
    ViewPaymentDto updatePayment(ViewPaymentDto dto);
}
