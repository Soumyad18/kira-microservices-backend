package com.example.kira.paymentservice.service.impl;

import com.example.kira.paymentservice.data.dao.IPaymentDao;
import com.example.kira.paymentservice.data.dto.*;
import com.example.kira.paymentservice.kafka.proxy.CustomerKafkaClient;
import com.example.kira.paymentservice.kafka.proxy.ProductKafkaClient;
import com.example.kira.paymentservice.kafka.proxy.NotificationKafkaClient;
import com.example.kira.paymentservice.service.IInvoiceGeneratorService;
import com.example.kira.paymentservice.service.IPaymentService;
import com.example.kira.paymentservice.service.IRazorpayService;
import com.razorpay.Payment;
import com.razorpay.Refund;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
public class PaymentServiceImpl implements IPaymentService {
    private final IPaymentDao IPaymentDao;
    private final IRazorpayService IRazorpayService;
    private final IInvoiceGeneratorService invoiceGeneratorService;
//    private final NotificationKafkaClient notificationKafkaClient;
//    private final CustomerKafkaClient customerFeign;
//    private final ProductKafkaClient productFeign;

    public PaymentServiceImpl(@Autowired IPaymentDao IPaymentDao,
                              @Autowired IRazorpayService IRazorpayService,
                              @Autowired IInvoiceGeneratorService invoiceGeneratorService,
                              @Autowired NotificationKafkaClient notificationKafkaClient,
                              @Autowired CustomerKafkaClient customerFeign,
                              @Autowired ProductKafkaClient productFeign) {
        this.IPaymentDao = IPaymentDao;
        this.IRazorpayService = IRazorpayService;
        this.invoiceGeneratorService = invoiceGeneratorService;
//        this.notificationKafkaClient = notificationKafkaClient;
//        this.customerFeign = customerFeign;
//        this.productFeign = productFeign;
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
//            CustomerDto customer = customerFeign.customerInfo(customer_id).getBody();

            bill.setCustomerName("John Doe");
            bill.setCustomerEmail("john.doe@example.com");
            bill.setCustomerPhone("1234567890");
//            if (customer != null) {
//                bill.setCustomerName(customer.getCustomerName());
//                bill.setCustomerEmail(customer.getCustomerEmail());
//                bill.setCustomerPhone(customer.getCustomerPhone());
//            }

//            bill.setCustomerAddress(customer.getAddress());

//            List<ProductItemDto> productList = productFeign.getProductDetails(order_id, status).getBody();
            List<ProductItemDto> productList = new ArrayList<>(List.of(new ProductItemDto("1", "Product1", 2, 10.0),new ProductItemDto("2", "Product2", 1, 20.0),new ProductItemDto("3", "Product3", 3, 15.0)));
            bill.setItems(productList);
            Double total = bill.getItems().stream()
                    .mapToDouble(item -> item.getUnitPrice() * item.getQuantity())
                    .sum();

            Double gst = total * 0.18; // 18% GST
            Double grandTotal = total + gst;

            bill.setTotalAmount(total);
            bill.setGstAmount(gst);
            bill.setGrandTotal(grandTotal);
            String InvoiceId = getInvoiceId();
            bill.setInvoiceId(InvoiceId);
            bill.setOrderDate(LocalDate.now());

            String path = invoiceGeneratorService.generateInvoicePdf(bill);

            ViewPaymentDto savedPayment = IPaymentDao.save(payment, order_id,customer_id, path,InvoiceId);
            SendNotificationRequest request = new SendNotificationRequest();
            request.setEventType("Payment Captured");
            request.setRecipientId(customer_id);
            request.setRole("Customer");
//            notificationKafkaClient.sendNotification(new FileSystemResource(savedPayment.getInvoicePath()), customer_id);
            log.info("Payment captured and saved. paymentId={}, orderId={}", razorpayPaymentId, order_id);
            return savedPayment;
        } else {
            log.warn("Payment not captured. status={}, paymentId={}", status, razorpayPaymentId);
            return null;
        }
    }
    private String getInvoiceId() {
        return "INV-" + Year.now().getValue() + "-"
                + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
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

    @Override
    public FileSystemResource fetchInvoice(String paymentId) {
        ViewPaymentDto dto = IPaymentDao.getByPaymentId(paymentId);
        return new FileSystemResource(dto.getInvoicePath());
    }
}
