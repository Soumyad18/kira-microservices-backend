package com.example.kira.paymentservice.data.dao.Impl;

import com.example.kira.paymentservice.advice.exception.DataNotFoundException;
import com.example.kira.paymentservice.data.dao.IPaymentDao;
import com.example.kira.paymentservice.data.db.enums.PaymentMethod;
import com.example.kira.paymentservice.data.db.model.Payment;
import com.example.kira.paymentservice.data.db.repository.IPaymentRepository;
import com.example.kira.paymentservice.data.dto.ViewPaymentDto;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;


@Repository
@Slf4j
public class PaymentDaoImpl implements IPaymentDao {

    private final IPaymentRepository IPaymentRepository;

    public PaymentDaoImpl(@Autowired IPaymentRepository IPaymentRepository) {
        this.IPaymentRepository = IPaymentRepository;
    }

    @Override
    public ViewPaymentDto save(com.razorpay.Payment payment, String order_id, String customer_id, String path, String invoiceId) {
        log.info("Saving payment for orderId={} with RazorpayPaymentId={}", order_id, payment.get("id"));
        Payment paymentEntity = new Payment();
        paymentEntity.setOrderId(order_id);
        paymentEntity.setCustomerId(customer_id);
        paymentEntity.setRazorpayOrderId(getStringSafely(payment, "order_id"));
        Object amountObj = payment.get("amount");
        if (amountObj instanceof Integer) {
            paymentEntity.setAmount((Integer) amountObj);
        } else if (amountObj instanceof Long) {
            paymentEntity.setAmount(((Long) amountObj).intValue());
        } else {
            log.warn("Unexpected amount type for paymentId={}: {}", payment.get("id"), amountObj);
            paymentEntity.setAmount(null);
        }

        paymentEntity.setStatus(getStringSafely(payment, "status"));

        String methodStr = getStringSafely(payment, "method");
        if (methodStr != null) {
            try {
                paymentEntity.setMethod(PaymentMethod.valueOf(methodStr.toUpperCase()));
            } catch (IllegalArgumentException e) {
                log.error("Invalid payment method '{}' for paymentId={}", methodStr, payment.get("id"));
            }
        }

        paymentEntity.setRazorpayPaymentId(payment.get("id"));
        paymentEntity.setRefundStatus(payment.get("refund_status") != null ? payment.get("refund_status").toString() : null);
        paymentEntity.setInvoiceId(invoiceId);
        paymentEntity.setInvoicePath(path);
        Payment saved = IPaymentRepository.save(paymentEntity);
        log.debug("Payment entity saved: {}", saved);
        log.debug("Raw Razorpay payment object: {}", payment);

        return mapToViewPaymentDto(paymentEntity);
    }

    private String getStringSafely(com.razorpay.Payment payment, String key) {
        Object val = payment.get(key);
        if (val == null || val == JSONObject.NULL) {
            log.debug("Key '{}' not found in Razorpay payment for paymentId={}", key, payment.get("id"));
            return null;
        }
        return val.toString();
    }

    @Override
    public ViewPaymentDto getByPaymentId(String paymentId) {
        log.info("Fetching payment by paymentId={}", paymentId);
        Payment payment = IPaymentRepository.findById(paymentId)
                .orElseThrow(() -> {
                    log.warn("Payment not found for paymentId={}", paymentId);
                    return new DataNotFoundException("Payment not found");
                });
        return mapToViewPaymentDto(payment);
    }

    @Override
    public ViewPaymentDto updatePayment(ViewPaymentDto dto) {
        log.info("Updating payment with paymentId={}", dto.getPaymentId());
        Payment payment = new Payment();
        BeanUtils.copyProperties(dto, payment);
        Payment saved = IPaymentRepository.save(payment);
        log.debug("Updated payment entity: {}", saved);
        return mapToViewPaymentDto(saved);
    }

    private ViewPaymentDto mapToViewPaymentDto(Payment payment) {
        ViewPaymentDto dto = new ViewPaymentDto();
        dto.setPaymentId(payment.getPaymentId());
        dto.setOrderId(payment.getOrderId());
        dto.setAmount(payment.getAmount());
        dto.setStatus(payment.getStatus());
        dto.setRazorpayPaymentId(payment.getRazorpayPaymentId());
        dto.setRazorpayOrderId(payment.getRazorpayOrderId());
        dto.setMethod(payment.getMethod());
        dto.setInvoiceId(payment.getInvoiceId());
        dto.setInvoicePath(payment.getInvoicePath());
        dto.setCreatedBy(payment.getCreatedBy());
        dto.setUpdatedBy(payment.getUpdatedBy());
        dto.setCreatedAt(payment.getCreatedAt());
        dto.setUpdatedAt(payment.getUpdatedAt());
        dto.setRefundStatus(payment.getRefundStatus());
        return dto;
    }
}
