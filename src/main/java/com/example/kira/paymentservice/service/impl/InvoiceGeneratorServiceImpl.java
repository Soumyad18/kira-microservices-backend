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

import org.springframework.core.io.FileSystemResource;
import org.springframework.stereotype.Service;

import com.example.kira.paymentservice.data.dto.BillDto;
import com.example.kira.paymentservice.service.IInvoiceGeneratorService;
import com.example.kira.paymentservice.util.CompanyInfo;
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

        private static final String INVOICE_DIR = "generated-invoices/";

        @Override
        public String generateInvoicePdf(BillDto bill) {

            // 1. Ensure output directory exists
            File dir = new File(INVOICE_DIR);
            if (!dir.exists()) {
                try {
                    Files.createDirectories(Paths.get(INVOICE_DIR));
                } catch (IOException e) {
                    // TODO Auto-generated catch block
                    throw new RuntimeException(e.getMessage());
                }
            }

            // 2. Convert LocalDate to java.util.Date (required by Jasper)
            Date invoiceDate = Optional.ofNullable(bill.getOrderDate())
                    .map(ld -> Date.from(ld.atStartOfDay(ZoneId.systemDefault()).toInstant()))
                    .orElse(new Date()); // fallback to current date

            // 3. Load and compile Jasper template
            InputStream template = getClass().getResourceAsStream("/reports/invoice_template.jrxml");
            if (template == null) {
                throw new IllegalStateException("Invoice template not found in /reports/");
            }
            JasperReport jasperReport;
            try {
                jasperReport = JasperCompileManager.compileReport(template);
            } catch (JRException e) {
                throw new RuntimeException(e.getMessage());
            }

            // 4. Prepare parameters (header, footer, summary)
            Map<String, Object> params = new HashMap<>();
            params.put("invoiceId", bill.getInvoiceId());
            params.put("customerName", bill.getCustomerName());
            params.put("customerAddress", Optional.ofNullable(bill.getCustomerAddress()).orElse("No Address Provided"));
            params.put("invoiceDate", invoiceDate);

            params.put("totalAmount", bill.getTotalAmount());
            params.put("gstAmount", bill.getGstAmount());
            params.put("grandTotal", bill.getGrandTotal());
            params.put("amountInWords", convert(bill.getGrandTotal()));

            // Static company details from utility class
            params.put("companyName", Optional.ofNullable(CompanyInfo.COMPANY_NAME).orElse("Your Company"));
            params.put("companyAddress", CompanyInfo.COMPANY_ADDRES);
            params.put("companyEmail", CompanyInfo.COMPANY_EMAIL);
            params.put("companyPhone", CompanyInfo.COMPANY_PHONE);

            // 5. Data source (line items/products)
            JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(bill.getItems());

            // 6. Fill report with data
            JasperPrint jasperPrint;
            try {
                jasperPrint = JasperFillManager.fillReport(jasperReport, params, dataSource);
            } catch (JRException e) {
                throw new RuntimeException(e.getMessage());
            }

            // 7. Define output file path
            String filePath = INVOICE_DIR + "invoice-" + bill.getInvoiceId() + ".pdf";

            // 8. Export to PDF
            try {
                JasperExportManager.exportReportToPdfFile(jasperPrint, filePath);
            } catch (JRException e) {
                throw new RuntimeException(e.getMessage());
            }

            // 9. Return absolute path
            return new File(filePath).getAbsolutePath();
        }

        // Converts numeric value to words
        private static String convert(Double number) {
            if (number == null) return "Zero";
            RuleBasedNumberFormat formatter =
                    new RuleBasedNumberFormat(Locale.US, RuleBasedNumberFormat.SPELLOUT);
            return formatter.format(number);
        }




        @Override
        public FileSystemResource getInvoicePdf(String invoiceId) {
            String filePath = INVOICE_DIR + "invoice-" + invoiceId + ".pdf";
            File file = new File(filePath);

            if (!file.exists()) {
//            throw new InvoiceNotFoundException("Invoice not found: " + invoiceId);
                throw new RuntimeException("Invoice not found: " + invoiceId);
            }
            return new FileSystemResource(file);
        }

    }



