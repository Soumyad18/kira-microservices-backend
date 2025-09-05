package com.example.kira.paymentservice.service.impl;

import com.example.kira.paymentservice.data.dto.RefundRequestDto;
import com.example.kira.paymentservice.data.dto.RequestDto;
import com.example.kira.paymentservice.service.IRazorpayService;
import com.example.kira.paymentservice.util.constents.ConstantFields;
import com.razorpay.*;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class RazorpayServiceImpl implements IRazorpayService {

    private final RazorpayClient razorpayClient;
    private final ConstantFields constantFields = new ConstantFields();

    public RazorpayServiceImpl(@Value("${razorpay.key}") String key,
                               @Value("${razorpay.secret}") String secret) {
        try {
            this.razorpayClient = new RazorpayClient(key, secret);
            log.info("Razorpay client initialized successfully with key={}", key);
        } catch (RazorpayException e) {
            log.error("Failed to initialize Razorpay client: {}", e.getMessage(), e);
            throw new IllegalStateException("Failed to initialize Razorpay client", e);
        }
    }

    @Override
    public String initiatePayment(RequestDto requestDto) {
        try {
            log.info("Initiating Razorpay payment for orderId={} with amount={}",
                    requestDto.getOrderId(), requestDto.getAmount());

            if (requestDto.getAmount() == null || requestDto.getAmount() <= 0
                    || requestDto.getOrderId() == null || requestDto.getOrderId().isEmpty()) {
                log.warn("Invalid payment request: {}", requestDto);
                throw new IllegalArgumentException("Invalid payment request data");
            }

            JSONObject orderRequest = new JSONObject();
            orderRequest.put("amount", requestDto.getAmount());
            orderRequest.put("currency", constantFields.getCURRENCY());
            orderRequest.put("receipt", requestDto.getOrderId());
            orderRequest.put("payment_capture", 1);

            Order order = razorpayClient.orders.create(orderRequest);
            log.debug("Razorpay order created: {}", order);
            return order.get("id");

        } catch (RazorpayException | IllegalArgumentException e) {
            log.error("Error creating Razorpay order: {}", e.getMessage(), e);
            throw new RuntimeException("Error creating Razorpay order: " + e.getMessage(), e);
        }
    }

    @Override
    public Payment fetchPaymentStatus(String paymentId) {
        try {
            log.info("Fetching payment status for paymentId={}", paymentId);
            Payment payment = razorpayClient.payments.fetch(paymentId);
            log.debug("Payment status response: {}", payment);
            return payment;
        } catch (RazorpayException e) {
            log.error("Error fetching payment status for paymentId={}: {}", paymentId, e.getMessage(), e);
            throw new RuntimeException("Error fetching payment status: " + e.getMessage(), e);
        }
    }

    @Override
    public Refund refund(RefundRequestDto request) {
        try {
            log.info("Processing refund for razorpayPaymentId={}", request.getRazorpayPaymentId());
            Refund refund = razorpayClient.payments.refund(request.getRazorpayPaymentId());
            log.debug("Refund response: {}", refund);
            return refund;
        } catch (RazorpayException e) {
            log.error("Error processing refund for paymentId={}: {}", request.getRazorpayPaymentId(), e.getMessage(), e);
            throw new RuntimeException("Error processing refund: " + e.getMessage(), e);
        }
    }
}