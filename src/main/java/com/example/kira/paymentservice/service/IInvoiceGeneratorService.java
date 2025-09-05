package com.example.kira.paymentservice.service;

import com.example.kira.paymentservice.data.dto.CustomerDto;
import org.springframework.core.io.FileSystemResource;

import com.example.kira.paymentservice.data.dto.BillDto;

public interface IInvoiceGeneratorService {

	String generateInvoicePdf(BillDto bill) ;

	FileSystemResource getInvoicePdf(String invoiceId);
	
}
