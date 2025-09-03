package com.example.kira.paymentservice.data.dao.Impl;

import com.example.kira.paymentservice.advice.exception.DataNotFoundException;
import com.example.kira.paymentservice.data.dao.PaymentDao;
import com.example.kira.paymentservice.data.db.enums.PaymentMethod;
import com.example.kira.paymentservice.data.db.model.Payment;
import com.example.kira.paymentservice.data.db.repository.PaymentRepository;
import com.example.kira.paymentservice.data.dto.ViewPaymentDto;
import org.json.JSONObject;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Repository
public class PaymentDaoImpl implements PaymentDao {
    private final PaymentRepository paymentRepository;

    public PaymentDaoImpl(@Autowired PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    @Override
    public ViewPaymentDto save(com.razorpay.Payment payment) {
        Payment paymentEntity = new Payment();
        paymentEntity.setOrderId(getStringSafely(payment, "order_id"));
        Object amountObj = payment.get("amount");
        if (amountObj instanceof Integer) {
            paymentEntity.setAmount((Integer) amountObj);
        } else if (amountObj instanceof Long) {
            paymentEntity.setAmount(((Long) amountObj).intValue());
        } else {
            paymentEntity.setAmount(null);
        }

        paymentEntity.setStatus(getStringSafely(payment, "status"));

        String methodStr = getStringSafely(payment, "method");
        if (methodStr != null) {
            paymentEntity.setMethod(PaymentMethod.valueOf(methodStr.toUpperCase()));
        }
        paymentEntity.setRazorpayPaymentId(payment.get("id"));
        paymentEntity.setCreatedAt(LocalDateTime.now());
        paymentEntity.setUpdatedAt(LocalDateTime.now());
        paymentEntity.setRefundStatus(payment.get("refund_status").toString());
        System.out.println(paymentEntity);
        Payment saved = paymentRepository.save(paymentEntity);
        System.out.println(saved);
        return mapToViewPaymentDto(saved);
    }
    private String getStringSafely(com.razorpay.Payment payment, String key) {
        Object val = payment.get(key);
        if (val == null || val == JSONObject.NULL) return null;
        return val.toString();
    }
    private Long getLong(com.razorpay.Payment payment, String key) {
        Object val = payment.get(key);
        if (val instanceof Long) return (Long) val;
        if (val instanceof Integer) return ((Integer) val).longValue();
        return null;
    }


    @Override
    public ViewPaymentDto getByPaymentId(String paymentId) {
        Payment payment = paymentRepository.findById(paymentId).orElseThrow(() -> new DataNotFoundException("Payment not found"));
        return mapToViewPaymentDto(payment);
    }

    @Override
    public ViewPaymentDto updatePayment(ViewPaymentDto dto) {
        Payment payment = new Payment();
        BeanUtils.copyProperties(dto, payment);
        Payment saved = paymentRepository.save(payment);
        return mapToViewPaymentDto(saved);
    }

    private ViewPaymentDto mapToViewPaymentDto(Payment payment) {
        ViewPaymentDto dto = new ViewPaymentDto();
        dto.setPaymentId(payment.getPaymentId());
        dto.setOrderId(payment.getOrderId());
        dto.setAmount(payment.getAmount());
        dto.setStatus(payment.getStatus());
        dto.setRazorpayPaymentId(payment.getRazorpayPaymentId());
        dto.setMethod(payment.getMethod());
        dto.setCreatedAt(payment.getCreatedAt());
        dto.setUpdatedAt(payment.getUpdatedAt());
        dto.setRefundStatus(payment.getRefundStatus());
        return dto;
    }

}
