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
import java.util.HashMap;
import java.util.Map;

@Repository
public class PaymentDaoImpl implements PaymentDao {
    private final PaymentRepository paymentRepository;

    public PaymentDaoImpl(@Autowired PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    @Override
    public ViewPaymentDto save(com.razorpay.Payment payment) {
        Payment paymentEntity = new Payment();
        paymentEntity.setRazorpayPaymentId(payment.get("id"));
        paymentEntity.setOrderId(payment.get("order_id"));
        paymentEntity.setAmount(payment.get("amount"));
        paymentEntity.setStatus(payment.get("status"));
        String methodStr =payment.get("method");
        if (methodStr != null) {
            paymentEntity.setMethod(PaymentMethod.valueOf(methodStr.toUpperCase()));
        }
        Long created = getLong(payment, "created_at");
        if (created != null) {
            paymentEntity.setCreatedAt(Instant.ofEpochSecond(created));
        }

        Long updated = getLong(payment, "updated_at");
        if (updated != null) {
            paymentEntity.setUpdatedAt(Instant.ofEpochSecond(updated));
        }

        JSONObject notesJson =payment.get("notes");
        if (notesJson != null) {
            Map<String, String> notesMap = new HashMap<>();
            for (String key : notesJson.keySet()) {
                notesMap.put(key, notesJson.getString(key));
            }
            paymentEntity.setNotes(notesMap);
        }
        String refundStatus =payment.get("refund_status");
        paymentEntity.setRefundStatus(refundStatus);
        paymentRepository.save(paymentEntity);
        return mapToViewPaymentDto(paymentEntity);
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

    private Long getLong(com.razorpay.Payment payment, String key) {
        Object val = payment.get(key);
        if (val instanceof Long) return (Long) val;
        if (val instanceof Integer) return ((Integer) val).longValue();
        return null;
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
        dto.setNotes(payment.getNotes());
        dto.setRefundStatus(payment.getRefundStatus());
        return dto;
    }

}
