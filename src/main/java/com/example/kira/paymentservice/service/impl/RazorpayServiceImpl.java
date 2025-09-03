package com.example.kira.paymentservice.service.impl;

import com.example.kira.paymentservice.data.dto.RefundRequestDto;
import com.example.kira.paymentservice.data.dto.RequestDto;
import com.example.kira.paymentservice.data.dto.UpiValidationRequestDto;
import com.example.kira.paymentservice.service.RazorpayService;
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
                    || requestDto.getCurrency() == null || requestDto.getCurrency().isEmpty()
                    || requestDto.getOrderId() == null || requestDto.getOrderId().isEmpty()) {
                throw new IllegalArgumentException("Invalid payment request data");
            }

            JSONObject orderRequest = new JSONObject();
            orderRequest.put("amount", requestDto.getAmount());
            orderRequest.put("currency", requestDto.getCurrency());
            orderRequest.put("receipt", requestDto.getOrderId());
            orderRequest.put("payment_capture", 1);

            if (requestDto.getNotes() != null && !requestDto.getNotes().isEmpty()) {
                orderRequest.put("notes", new JSONObject(requestDto.getNotes()));
            }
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
    public boolean validateUpi(UpiValidationRequestDto request) {
        try {
            String key = System.getenv("RAZORPAY_KEY");
            String secret = System.getenv("RAZORPAY_SECRET");
            String auth = key + ":" + secret;
            String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes());

            WebClient webClient = WebClient.builder()
                    .baseUrl("https://api.razorpay.com/v1")
                    .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .defaultHeader(HttpHeaders.AUTHORIZATION, "Basic " + encodedAuth)
                    .build();
            String requestBody = "{\"vpa\":\"" + request.getVpa() + "\"}";
            String responseBody = webClient.post()
                    .uri("/vpa/validate")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            org.json.JSONObject jsonResponse = new org.json.JSONObject(responseBody);
            return jsonResponse.getBoolean("valid");
        } catch (Exception e) {
            throw new RuntimeException("Error validating UPI ID: " + e.getMessage());
        }
    }
    @Override
    public Refund refund(RefundRequestDto request) {
        try {
            JSONObject refundRequest = new JSONObject();
            refundRequest.put("payment_id", request.getRazorpayPaymentId());
            refundRequest.put("amount", request.getAmount());
            return razorpayClient.payments.refund(request.getRazorpayPaymentId(), refundRequest);

        } catch (RazorpayException e) {
            throw new RuntimeException("Error processing refund: " + e.getMessage());
        }
    }
}

