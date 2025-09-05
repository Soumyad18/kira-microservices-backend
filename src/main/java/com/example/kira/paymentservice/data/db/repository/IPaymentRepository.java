package com.example.kira.paymentservice.data.db.repository;

import com.example.kira.paymentservice.data.db.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IPaymentRepository extends JpaRepository<Payment,String> {
}
