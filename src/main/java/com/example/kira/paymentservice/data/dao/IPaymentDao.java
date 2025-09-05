package com.example.kira.paymentservice.data.dao;

import com.example.kira.paymentservice.data.dto.ViewPaymentDto;
import com.razorpay.Payment;

public interface IPaymentDao {
    ViewPaymentDto save(Payment payment, String order_id, String customer_id, String path, String invoiceId);
    ViewPaymentDto getByPaymentId(String paymentId);
    ViewPaymentDto updatePayment(ViewPaymentDto dto);
}
