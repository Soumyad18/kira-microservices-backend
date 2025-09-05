package com.example.kira.paymentservice.service.impl;

import com.example.kira.paymentservice.data.dao.IPaymentDao;
import com.example.kira.paymentservice.data.dto.*;
import com.example.kira.paymentservice.feign.ICustomerFeignInterface;
import com.example.kira.paymentservice.feign.IProductFeignInterface;
import com.example.kira.paymentservice.service.IInvoiceGeneratorService;
import com.example.kira.paymentservice.service.IPaymentService;
import com.example.kira.paymentservice.service.IRazorpayService;
import com.razorpay.Customer;
import com.razorpay.Payment;
import com.razorpay.Refund;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Year;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
public class PaymentServiceImpl implements IPaymentService {
    private final IPaymentDao IPaymentDao;
    private final IRazorpayService IRazorpayService;

    @Autowired
    private ICustomerFeignInterface customerFeign;

    @Autowired
    private IProductFeignInterface productFeign;

    @Autowired
    private IInvoiceGeneratorService invoiceGeneratorService;

    public PaymentServiceImpl(@Autowired IPaymentDao IPaymentDao, @Autowired IRazorpayService IRazorpayService) {
        this.IPaymentDao = IPaymentDao;
        this.IRazorpayService = IRazorpayService;
    }

    @Override
    public String initiatePayment(RequestDto requestDto) {
        log.info("Initiating payment for request: {}", requestDto);
        String response = IRazorpayService.initiatePayment(requestDto);
        log.debug("Payment initiation response: {}", response);
        return response;
    }

    @Override
    public ViewPaymentDto refund(RefundRequestDto request) {
        log.info("Processing refund for paymentId: {}", request.getPaymentId());
        Refund refund = IRazorpayService.refund(request);
        log.debug("Refund response from Razorpay: {}", refund);

        ViewPaymentDto dto = IPaymentDao.getByPaymentId(request.getPaymentId());
        dto.setRefundStatus(refund.get("status"));
        ViewPaymentDto updatedPayment = IPaymentDao.updatePayment(dto);

        log.info("Refund processed successfully. paymentId={}, status={}", request.getPaymentId(), refund.get("status"));
        return updatedPayment;
    }

    @Override
    public ViewPaymentDto fetchPaymentStatus(String razorpayPaymentId, String order_id, String customer_id) {
        log.info("Fetching payment status for razorpayPaymentId={} and orderId={}", razorpayPaymentId, order_id);
        Payment payment = IRazorpayService.fetchPaymentStatus(razorpayPaymentId);
        String status = payment.get("status");
        log.debug("Payment status from Razorpay: {}", status);

        if ("captured".equalsIgnoreCase(status)) {


            BillDto bill = new BillDto();

// customer info (from feign client)
            CustomerDto customer = customerFeign.customerInfo(customer_id);


            bill.setCustomerName(customer.getCustomerName());
            bill.setCustomerEmail(customer.getCustomerEmail());
            bill.setCustomerPhone(customer.getCustomerPhone());
//            bill.setCustomerAddress(customer.getAddress());

// products (from feign client)

            List<ProductItemDto> productList = productFeign.getProductDetails(order_id, status).getBody();


            bill.setItems(productList);

// calculate total using Double
            Double total = bill.getItems().stream()
                    .mapToDouble(item -> item.getPrice() * item.getQuantity())
                    .sum();

            Double gst = total * 0.18; // 18% GST
            Double grandTotal = total + gst;

            bill.setTotalAmount(total);
            bill.setGstAmount(gst);
            bill.setGrandTotal(grandTotal);

// set invoice ID and order date
            bill.setInvoiceId(getInvoiceId());
            bill.setOrderDate(LocalDate.now());


            ViewPaymentDto savedPayment = IPaymentDao.save(payment, order_id,customer_id, getInvoiceId());

            invoiceGeneratorService.generateInvoicePdf(bill);

            log.info("Payment captured and saved. paymentId={}, orderId={}", razorpayPaymentId, order_id);
            return savedPayment;
        } else {
            log.warn("Payment not captured. status={}, paymentId={}", status, razorpayPaymentId);
            return null;
        }
    }


    private String getInvoiceId() {
        // Generate unique invoice number (INV-2025-<random>)
        String invoiceNumber = "INV-" + Year.now().getValue() + "-"
                + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return invoiceNumber;
    }


    @Override
    public ViewPaymentDto fetchPayment(String paymentId) {
        log.info("Fetching payment details for paymentId={}", paymentId);
        ViewPaymentDto dto = IPaymentDao.getByPaymentId(paymentId);
        if (dto != null) {
            log.debug("Payment details fetched: {}", dto);
        } else {
            log.warn("No payment found for paymentId={}", paymentId);
        }
        return dto;
    }
}
