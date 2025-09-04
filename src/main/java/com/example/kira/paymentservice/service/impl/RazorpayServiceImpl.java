package com.example.kira.paymentservice.service.impl;

import com.example.kira.paymentservice.data.dto.RefundRequestDto;
import com.example.kira.paymentservice.data.dto.RequestDto;
import com.example.kira.paymentservice.data.dto.UpiValidationRequestDto;
import com.example.kira.paymentservice.service.RazorpayService;
import com.example.kira.paymentservice.util.constents.ConstantFields;
import com.razorpay.*;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Base64;

@Service
public class RazorpayServiceImpl implements RazorpayService {
    private final RazorpayClient razorpayClient;
    private final ConstantFields constantFields = new ConstantFields();

    public RazorpayServiceImpl(@Value("${razorpay.key}") String key,
                               @Value("${razorpay.secret}") String secret) {
        try {
            this.razorpayClient = new RazorpayClient(key, secret);
        } catch (RazorpayException e) {
            throw new IllegalStateException("Failed to initialize Razorpay client", e);
        }
    }

    @Override
    public String initiatePayment(RequestDto requestDto) {
        try {
            if (requestDto.getAmount() == null || requestDto.getAmount() <= 0
                    || requestDto.getOrderId() == null || requestDto.getOrderId().isEmpty()) {
                throw new IllegalArgumentException("Invalid payment request data");
            }

            JSONObject orderRequest = new JSONObject();
            orderRequest.put("amount", requestDto.getAmount());
            orderRequest.put("currency", constantFields.getCURRENCY());
            orderRequest.put("receipt", requestDto.getOrderId());
            orderRequest.put("payment_capture", 1);
            Order order = razorpayClient.orders.create(orderRequest);
            return order.get("id");

        } catch (RazorpayException | IllegalArgumentException e) {
            throw new RuntimeException("Error creating Razorpay order: " + e.getMessage());
        }
    }
    @Override
    public Payment fetchPaymentStatus(String paymentId) {
        try {
            return razorpayClient.payments.fetch(paymentId);
        } catch (RazorpayException e) {
            throw new RuntimeException("Error fetching payment status: " + e.getMessage());
        }
    }
    @Override
    public Refund refund(RefundRequestDto request) {
        try {
            return razorpayClient.payments.refund(request.getRazorpayPaymentId());

        } catch (RazorpayException e) {
            throw new RuntimeException("Error processing refund: " + e.getMessage());
        }
    }
}

