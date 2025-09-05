package com.example.kira.paymentservice.service.impl;



import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.ZoneId;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import com.example.kira.paymentservice.advice.exception.InvalidBillDataException;
import com.example.kira.paymentservice.advice.exception.InvoiceGenerationException;
import com.example.kira.paymentservice.advice.exception.InvoiceNotFoundException;
import com.example.kira.paymentservice.advice.exception.InvoiceStorageException;
import com.example.kira.paymentservice.util.constents.ConstantFields;
import org.springframework.core.io.FileSystemResource;
import org.springframework.stereotype.Service;

import com.example.kira.paymentservice.data.dto.BillDto;
import com.example.kira.paymentservice.service.IInvoiceGeneratorService;

import java.nio.file.Path;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.example.kira.paymentservice.data.dto.ProductItemDto;

import com.ibm.icu.text.RuleBasedNumberFormat;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;

@Service
public class InvoiceGeneratorServiceImpl implements IInvoiceGeneratorService {

    private static final Logger log = LoggerFactory.getLogger(InvoiceGeneratorServiceImpl.class);

    private static final Path INVOICE_DIR_PATH = Paths.get("generated-invoices");

    @Override
    public String generateInvoicePdf(BillDto bill) {
        // ------- 1) Input validation (fail fast) -------
        validateBill(bill);

        final String invoiceId = bill.getInvoiceId();

        // ------- 2) Build target file path (idempotent by design) -------
        Path targetPath = INVOICE_DIR_PATH.resolve("invoice-" + invoiceId + ".pdf");
        File targetFile = targetPath.toFile();

        // If file already exists, return it (idempotency): avoids regenerating same invoice
        if (Files.exists(targetPath)) {
            log.info("Invoice PDF already exists for invoiceId={} at {}", invoiceId, targetPath.toAbsolutePath());
            return targetPath.toAbsolutePath().toString();
        }

        // ------- 3) Ensure output directory exists -------
        try {
            if (!Files.exists(INVOICE_DIR_PATH)) {
                Files.createDirectories(INVOICE_DIR_PATH);
                log.info("Created invoices directory: {}", INVOICE_DIR_PATH.toAbsolutePath());
            }
        } catch (IOException e) {
            log.error("Failed to create invoice directory {} for invoiceId={}", INVOICE_DIR_PATH, invoiceId, e);
            throw new InvoiceStorageException("Failed to create invoice directory", e);
        }

        // ------- 4) Prepare parameters for Jasper -------
        Date invoiceDate = Optional.ofNullable(bill.getOrderDate())
                .map(ld -> Date.from(ld.atStartOfDay(ZoneId.systemDefault()).toInstant()))
                .orElse(new Date());

        Map<String, Object> params = new HashMap<>();
        params.put("invoiceId", invoiceId);
        params.put("invoiceDate", invoiceDate);
        params.put("customerName", Optional.ofNullable(bill.getCustomerName()).orElse("Unknown Customer"));
        params.put("customerAddress", Optional.ofNullable(bill.getCustomerAddress()).orElse(""));
        // totals - null-safe
        params.put("totalAmount", Optional.ofNullable(bill.getTotalAmount()).orElse(0.0));
        params.put("gstAmount", Optional.ofNullable(bill.getGstAmount()).orElse(0.0));
        params.put("grandTotal", Optional.ofNullable(bill.getGrandTotal()).orElse(0.0));
        params.put("amountInWords", convert(Optional.ofNullable(bill.getGrandTotal()).orElse(0.0)));

        // company info - replace with your CompanyInfo util or config
        params.put("companyName", ConstantFields.COMPANY_NAME);
        params.put("companyAddress", ConstantFields.COMPANY_ADDRES);
        params.put("companyEmail", ConstantFields.COMPANY_EMAIL);
        params.put("companyPhone", ConstantFields.COMPANY_PHONE);

        List<ProductItemDto> items = Optional.ofNullable(bill.getItems()).orElse(List.of());
        JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(items);

        // ------- 6) Compile, fill and export the report -------
        try (InputStream templateStream = getClass().getResourceAsStream("/reports/invoice_template.jrxml")) {

            if (templateStream == null) {
                log.error("JRXML template not found under /reports/invoice_template.jrxml for invoiceId={}", invoiceId);
                throw new InvoiceGenerationException("Invoice template not found in resources");
            }

            // Note: compiling every time is simple but slower in high throughput systems.
            // Consider compiling once and caching the JasperReport instance if template doesn't change.
            JasperReport jasperReport = JasperCompileManager.compileReport(templateStream);
            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, params, dataSource);

            // Export to disk (wrap JRException -> InvoiceGenerationException if occurs)
            try {
                JasperExportManager.exportReportToPdfFile(jasperPrint, targetPath.toString());
                log.info("Invoice generated: invoiceId={} file={}", invoiceId, targetPath.toAbsolutePath());
                return targetPath.toAbsolutePath().toString();
            } catch (JRException jrExportEx) {
                log.error("Failed to export invoice PDF for invoiceId={}", invoiceId, jrExportEx);
                throw new InvoiceStorageException("Failed to write invoice PDF to disk", jrExportEx);
            }

        } catch (JRException jrEx) {
            log.error("Jasper error while generating invoice for invoiceId={}", invoiceId, jrEx);
            throw new InvoiceGenerationException("Failed to generate invoice (report error)", jrEx);

        } catch (IOException ioEx) {
            // IO errors from reading the template stream or other IO ops
            log.error("I/O error during invoice generation for invoiceId={}", invoiceId, ioEx);
            throw new InvoiceStorageException("I/O failure during invoice generation", ioEx);
        }
    }

    // ----- validation helper -----
    private void validateBill(BillDto bill) {
        if (bill == null) {
            throw new InvalidBillDataException("bill payload must not be null");
        }
        if (bill.getInvoiceId() == null || bill.getInvoiceId().isBlank()) {
            throw new InvalidBillDataException("invoiceId must be provided on BillDto");
        }
        if (bill.getCustomerName() == null || bill.getCustomerName().isBlank()) {
            throw new InvalidBillDataException("customerName must be provided");
        }
        if (bill.getItems() == null || bill.getItems().isEmpty()) {
            throw new InvalidBillDataException("invoice must contain at least one product item");
        }
        // validate each item
        for (ProductItemDto item : bill.getItems()) {
            if (item.getProductName() == null || item.getProductName().isBlank()) {
                throw new InvalidBillDataException("product name missing for one of items");
            }
            if (item.getQuantity() == null || item.getQuantity() <= 0) {
                throw new InvalidBillDataException("invalid quantity for product: " + item.getProductName());
            }
            if (item.getUnitPrice() == null || item.getUnitPrice() < 0) {
                throw new InvalidBillDataException("invalid price for product: " + item.getProductName());
            }
        }
    }

    private static String convert(Double number) {
        if (number == null) return "Zero";
        RuleBasedNumberFormat formatter = new RuleBasedNumberFormat(Locale.US, RuleBasedNumberFormat.SPELLOUT);
        return formatter.format(number.doubleValue());
    }

    @Override
    public FileSystemResource getInvoicePdf(String invoiceId) {
        String filePath = INVOICE_DIR_PATH + "/invoice-" + invoiceId + ".pdf";
        File file = new File(filePath);
        System.out.println(filePath);
        if (!file.exists()) {
        throw new InvoiceNotFoundException("Invoice not found: " + invoiceId);
        }
        return new FileSystemResource(file);
    }

}



