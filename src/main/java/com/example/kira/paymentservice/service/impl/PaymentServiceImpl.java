package com.example.kira.paymentservice.service.impl;

import com.example.kira.paymentservice.data.dao.PaymentDao;
import com.example.kira.paymentservice.data.dto.RefundRequestDto;
import com.example.kira.paymentservice.data.dto.RequestDto;
import com.example.kira.paymentservice.data.dto.ViewPaymentDto;
import com.example.kira.paymentservice.service.PaymentService;
import com.example.kira.paymentservice.service.RazorpayService;
import com.razorpay.Payment;
import com.razorpay.Refund;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class PaymentServiceImpl implements PaymentService {
    private final PaymentDao paymentDao;
    private final RazorpayService razorpayService;

    public PaymentServiceImpl(@Autowired PaymentDao paymentDao, @Autowired RazorpayService razorpayService) {
        this.paymentDao = paymentDao;
        this.razorpayService = razorpayService;
    }

    @Override
    public String initiatePayment(RequestDto requestDto) {
        log.info("Initiating payment for request: {}", requestDto);
        String response = razorpayService.initiatePayment(requestDto);
        log.debug("Payment initiation response: {}", response);
        return response;
    }

    @Override
    public ViewPaymentDto refund(RefundRequestDto request) {
        log.info("Processing refund for paymentId: {}", request.getPaymentId());
        Refund refund = razorpayService.refund(request);
        log.debug("Refund response from Razorpay: {}", refund);

        ViewPaymentDto dto = paymentDao.getByPaymentId(request.getPaymentId());
        dto.setRefundStatus(refund.get("status"));
        ViewPaymentDto updatedPayment = paymentDao.updatePayment(dto);

        log.info("Refund processed successfully. paymentId={}, status={}", request.getPaymentId(), refund.get("status"));
        return updatedPayment;
    }

    @Override
    public ViewPaymentDto fetchPaymentStatus(String razorpayPaymentId, String order_id, String customer_id) {
        log.info("Fetching payment status for razorpayPaymentId={} and orderId={}", razorpayPaymentId, order_id);
        Payment payment = razorpayService.fetchPaymentStatus(razorpayPaymentId);
        String status = payment.get("status");
        log.debug("Payment status from Razorpay: {}", status);

        if ("captured".equalsIgnoreCase(status)) {
            ViewPaymentDto savedPayment = paymentDao.save(payment, order_id,customer_id);
            log.info("Payment captured and saved. paymentId={}, orderId={}", razorpayPaymentId, order_id);
            return savedPayment;
        } else {
            log.warn("Payment not captured. status={}, paymentId={}", status, razorpayPaymentId);
            return null;
        }
    }

    @Override
    public ViewPaymentDto fetchPayment(String paymentId) {
        log.info("Fetching payment details for paymentId={}", paymentId);
        ViewPaymentDto dto = paymentDao.getByPaymentId(paymentId);
        if (dto != null) {
            log.debug("Payment details fetched: {}", dto);
        } else {
            log.warn("No payment found for paymentId={}", paymentId);
        }
        return dto;
    }
}
