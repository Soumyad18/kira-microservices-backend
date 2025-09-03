package com.example.kira.paymentservice.service.impl;

import com.example.kira.paymentservice.data.dao.PaymentDao;
import com.example.kira.paymentservice.data.dto.RefundRequestDto;
import com.example.kira.paymentservice.data.dto.RequestDto;
import com.example.kira.paymentservice.data.dto.UpiValidationRequestDto;
import com.example.kira.paymentservice.data.dto.ViewPaymentDto;
import com.example.kira.paymentservice.service.PaymentService;
import com.example.kira.paymentservice.service.RazorpayService;
import com.razorpay.Refund;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PaymentServiceImpl implements PaymentService {
    private final PaymentDao paymentDao;
    private final RazorpayService razorpayService;

    public PaymentServiceImpl(@Autowired PaymentDao paymentDao, @Autowired RazorpayService razorpayService) {
        this.paymentDao = paymentDao;
        this.razorpayService = razorpayService;
    }

    @Override
    public String initiatePayment(RequestDto requestDto) {
        return razorpayService.initiatePayment(requestDto);
    }

    @Override
    public ViewPaymentDto refund(RefundRequestDto request) {
        Refund refund = razorpayService.refund(request);
        System.out.println(refund);
        ViewPaymentDto dto = paymentDao.getByPaymentId(request.getPaymentId());
        dto.setRefundStatus(refund.get("status"));
        dto.setRefundId(refund.get("id"));
        return paymentDao.updatePayment(dto);
    }

    @Override
    public ViewPaymentDto fetchPaymentStatus(String paymentId) {
        com.razorpay.Payment payment = razorpayService.fetchPaymentStatus(paymentId);
        String status = payment.get("status");
        if("captured".equalsIgnoreCase(status)){
           return paymentDao.save(payment);
        }else{
            return null;
        }
    }

    @Override
    public boolean validateUpi(UpiValidationRequestDto request) {
        return razorpayService.validateUpi(request);
    }
}
