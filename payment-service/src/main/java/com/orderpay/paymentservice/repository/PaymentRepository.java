package com.orderpay.paymentservice.repository;

import com.orderpay.paymentservice.entity.Payment;
import com.orderpay.paymentservice.enums.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByPaymentReference(String paymentReference);

    Optional<Payment> findByOrderNumber(String orderNumber);

    List<Payment> findByStatus(PaymentStatus status);

    boolean existsByPaymentReference(String paymentReference);
}