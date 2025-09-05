package com.example.kira.paymentservice.controller;

import com.example.kira.paymentservice.data.dto.RefundRequestDto;
import com.example.kira.paymentservice.data.dto.RequestDto;
import com.example.kira.paymentservice.data.dto.ResponseDto;
import com.example.kira.paymentservice.service.IInvoiceGeneratorService;
import com.example.kira.paymentservice.service.IPaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/payment")
@Tag(name = "Payment API", description = "APIs for initiating, refunding, and checking payment status")
public class PaymentController {
    private final IPaymentService paymentService;
    private final IInvoiceGeneratorService invoiceGeneratorService;
    public PaymentController(@Autowired IPaymentService paymentService, @Autowired IInvoiceGeneratorService invoiceGeneratorService) {
        this.paymentService = paymentService;
        this.invoiceGeneratorService = invoiceGeneratorService;
    }

    @Operation(summary = "Initiate Payment", description = "Starts a new payment process with Razorpay.")
    @PostMapping("/initiate")
    public ResponseEntity<ResponseDto> initiatePayment(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Payment request details",
                    required = true
            )
            @RequestBody RequestDto requestDto) {
        return ResponseEntity.ok(new ResponseDto(false, paymentService.initiatePayment(requestDto), "Payment Initiated"));
    }

    @Operation(summary = "Refund Payment", description = "Initiates a refund for a given payment.")
    @PostMapping("/refund")
    public ResponseEntity<ResponseDto> refundPayment(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Refund request details",
                    required = true
            )
            @RequestBody RefundRequestDto requestDto) {
        return ResponseEntity.ok(new ResponseDto(false, paymentService.refund(requestDto), "Payment Refunded"));
    }

    @Operation(summary = "Get Payment Status", description = "Fetches the current status of a payment using Razorpay Payment ID and Order ID.")
    @PostMapping("/status/{order_id}/{customer_id}")
    public ResponseEntity<ResponseDto> getPaymentStatus(
            @Parameter(description = "Razorpay Payment ID", required = true) @RequestBody String razorpayPaymentId,
            @Parameter(description = "Order ID", required = true) @PathVariable String order_id,@Parameter(description = "Customer ID", required = true) @PathVariable String customer_id) {
        return ResponseEntity.ok(new ResponseDto(false, paymentService.fetchPaymentStatus(razorpayPaymentId, order_id,customer_id), "Payment Status Fetched"));
    }

    @Operation(summary = "Get Payment by ID", description = "Fetch payment details using Razorpay Payment ID.")
    @GetMapping("/get-payment-by-payment-id/{payment_id}")
    public ResponseEntity<ResponseDto> getPaymentById(
            @Parameter(description = "Razorpay Payment ID", required = true) @PathVariable String payment_id) {
        return ResponseEntity.ok(new ResponseDto(false, paymentService.fetchPayment(payment_id), "Payment Fetched"));
    }

    @GetMapping("/{invoiceId}/pdf")
    public ResponseEntity<FileSystemResource> downloadInvoice(@PathVariable String invoiceId) {
        FileSystemResource resource = invoiceGeneratorService.getInvoicePdf(invoiceId);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=" + resource.getFilename())
                .contentType(MediaType.APPLICATION_PDF)
                .body(resource);
    }

}
