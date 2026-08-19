package com.orderpay.paymentservice.controller;

import com.orderpay.paymentservice.dto.PaymentRequest;
import com.orderpay.paymentservice.dto.PaymentResponse;
import com.orderpay.paymentservice.entity.Payment;
import com.orderpay.paymentservice.enums.PaymentStatus;
import com.orderpay.paymentservice.service.PaymentService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // PROCESS PAYMENT
    @PostMapping
    public ResponseEntity<PaymentResponse> processPayment(
            @Valid @RequestBody PaymentRequest request) {

        Payment payment = paymentService.processPayment(request);

        return new ResponseEntity<>(
                mapToResponse(payment),
                HttpStatus.CREATED
        );
    }

    // GET ALL PAYMENTS
    @GetMapping
    public ResponseEntity<List<PaymentResponse>> getAllPayments() {

        List<PaymentResponse> responses =
                paymentService.getAllPayments()
                        .stream()
                        .map(this::mapToResponse)
                        .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }

    // GET PAYMENT BY ID
    @GetMapping("/{id}")
    public ResponseEntity<PaymentResponse> getPaymentById(
            @PathVariable Long id) {

        Payment payment = paymentService.getPaymentById(id);

        return ResponseEntity.ok(mapToResponse(payment));
    }

    // GET PAYMENT BY REFERENCE
    @GetMapping("/reference/{paymentReference}")
    public ResponseEntity<PaymentResponse> getPaymentByReference(
            @PathVariable String paymentReference) {

        Payment payment =
                paymentService.getPaymentByReference(paymentReference);

        return ResponseEntity.ok(mapToResponse(payment));
    }

    // GET PAYMENT BY ORDER
    @GetMapping("/order/{orderNumber}")
    public ResponseEntity<PaymentResponse> getPaymentByOrderNumber(
            @PathVariable String orderNumber) {

        Payment payment =
                paymentService.getPaymentByOrderNumber(orderNumber);

        return ResponseEntity.ok(mapToResponse(payment));
    }

    // GET PAYMENTS BY STATUS
    @GetMapping("/status/{status}")
    public ResponseEntity<List<PaymentResponse>> getPaymentsByStatus(
            @PathVariable PaymentStatus status) {

        List<PaymentResponse> responses =
                paymentService.getPaymentsByStatus(status)
                        .stream()
                        .map(this::mapToResponse)
                        .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }

    // REFUND PAYMENT
    @PostMapping("/{id}/refund")
    public ResponseEntity<PaymentResponse> refundPayment(
            @PathVariable Long id) {

        Payment refundedPayment =
                paymentService.refundPayment(id);

        return ResponseEntity.ok(mapToResponse(refundedPayment));
    }

    private PaymentResponse mapToResponse(Payment payment) {

        PaymentResponse response = new PaymentResponse();

        response.setId(payment.getId());
        response.setPaymentReference(
                payment.getPaymentReference()
        );
        response.setOrderNumber(
                payment.getOrderNumber()
        );
        response.setAmount(
                payment.getAmount()
        );
        response.setPaymentMethod(
                payment.getPaymentMethod()
        );
        response.setStatus(
                payment.getStatus()
        );
        response.setTransactionReference(
                payment.getTransactionReference()
        );
        response.setCreatedAt(
                payment.getCreatedAt()
        );
        response.setUpdatedAt(
                payment.getUpdatedAt()
        );

        return response;
    }
}