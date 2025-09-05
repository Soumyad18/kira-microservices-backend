package com.example.kira.orderservice.advice.globalexception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import com.example.kira.orderservice.advice.exception.DataNotFound;
import com.example.kira.orderservice.advice.exception.PaymentException;

@RestControllerAdvice
public class GlobalExceptionHandler {
	
	@ExceptionHandler(DataNotFound.class)
	public ResponseEntity<DataNotFound> dataNotFoundexception(DataNotFound d) {
		return new ResponseEntity(d,HttpStatus.NOT_FOUND);
		
	}
	
	@ExceptionHandler(PaymentException.class)
	public  ResponseEntity<PaymentException> paymentException(PaymentException p) {
					
		return new ResponseEntity(p,HttpStatus.PAYMENT_REQUIRED);
	}

}
