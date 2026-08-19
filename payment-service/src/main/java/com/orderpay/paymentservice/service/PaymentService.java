package com.orderpay.paymentservice.service;

import com.orderpay.paymentservice.dto.PaymentRequest;
import com.orderpay.paymentservice.entity.IdempotencyRecord;
import com.orderpay.paymentservice.entity.Payment;
import com.orderpay.paymentservice.enums.PaymentStatus;
import com.orderpay.paymentservice.exception.DuplicatePaymentException;
import com.orderpay.paymentservice.exception.PaymentFailedException;
import com.orderpay.paymentservice.exception.PaymentNotFoundException;
import com.orderpay.paymentservice.gateway.MockPaymentGateway;
import com.orderpay.paymentservice.repository.IdempotencyRepository;
import com.orderpay.paymentservice.repository.PaymentRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final IdempotencyRepository idempotencyRepository;
    private final MockPaymentGateway mockPaymentGateway;
    private final RedisIdempotencyService redisIdempotencyService;

    public PaymentService(
            PaymentRepository paymentRepository,
            IdempotencyRepository idempotencyRepository,
            MockPaymentGateway mockPaymentGateway,
            RedisIdempotencyService redisIdempotencyService) {

        this.paymentRepository = paymentRepository;
        this.idempotencyRepository = idempotencyRepository;
        this.mockPaymentGateway = mockPaymentGateway;
        this.redisIdempotencyService = redisIdempotencyService;
    }

    // CREATE / PROCESS PAYMENT
    @Transactional
    public Payment processPayment(PaymentRequest request) {

        /*
         * STEP 1:
         * Check Redis first because it is faster than the database.
         */
        Payment redisPayment =
                redisIdempotencyService.getPayment(
                        request.getIdempotencyKey()
                );

        if (redisPayment != null) {

            return redisPayment;
        }

        /*
         * STEP 2:
         * Redis did not contain the payment.
         * Check the durable MySQL idempotency record.
         */
        IdempotencyRecord existingRecord =
                idempotencyRepository
                        .findByIdempotencyKey(
                                request.getIdempotencyKey()
                        )
                        .orElse(null);

        if (existingRecord != null) {

            Payment existingPayment =
                    paymentRepository
                            .findByPaymentReference(
                                    existingRecord.getPaymentReference()
                            )
                            .orElseThrow(() ->
                                    new DuplicatePaymentException(
                                            "Payment already processed "
                                                    + "for idempotency key: "
                                                    + request.getIdempotencyKey()
                                    )
                            );

            /*
             * Re-populate Redis so the next duplicate request
             * can be served directly from Redis.
             */
            redisIdempotencyService.savePayment(
                    request.getIdempotencyKey(),
                    existingPayment
            );

            return existingPayment;
        }

        /*
         * STEP 3:
         * Create a new payment.
         */
        Payment payment = new Payment();

        payment.setPaymentReference(
                generatePaymentReference()
        );

        payment.setOrderNumber(
                request.getOrderNumber()
        );

        payment.setAmount(
                request.getAmount()
        );

        payment.setPaymentMethod(
                request.getPaymentMethod()
        );

        payment.setStatus(
                PaymentStatus.PENDING
        );

        Payment savedPayment =
                paymentRepository.save(payment);

        try {

            /*
             * STEP 4:
             * Call mock external payment gateway.
             */
            String transactionReference =
                    mockPaymentGateway.processPayment(request);

            savedPayment.setTransactionReference(
                    transactionReference
            );

            savedPayment.setStatus(
                    PaymentStatus.SUCCESS
            );

        } catch (Exception exception) {

            savedPayment.setStatus(
                    PaymentStatus.FAILED
            );

            paymentRepository.save(savedPayment);

            throw new PaymentFailedException(
                    "Payment processing failed for order: "
                            + request.getOrderNumber()
            );
        }

        /*
         * STEP 5:
         * Persist completed payment.
         */
        Payment completedPayment =
                paymentRepository.save(savedPayment);

        /*
         * STEP 6:
         * Save durable idempotency record in MySQL.
         */
        IdempotencyRecord idempotencyRecord =
                new IdempotencyRecord();

        idempotencyRecord.setIdempotencyKey(
                request.getIdempotencyKey()
        );

        idempotencyRecord.setPaymentReference(
                completedPayment.getPaymentReference()
        );

        idempotencyRepository.save(
                idempotencyRecord
        );

        /*
         * STEP 7:
         * Save completed payment in Redis for fast
         * duplicate-request lookup.
         */
        redisIdempotencyService.savePayment(
                request.getIdempotencyKey(),
                completedPayment
        );

        return completedPayment;
    }

    // GET ALL
    public List<Payment> getAllPayments() {

        return paymentRepository.findAll();
    }

    // GET BY ID
    public Payment getPaymentById(Long id) {

        return paymentRepository.findById(id)
                .orElseThrow(() ->
                        new PaymentNotFoundException(id));
    }

    // GET BY PAYMENT REFERENCE
    public Payment getPaymentByReference(
            String paymentReference) {

        return paymentRepository
                .findByPaymentReference(paymentReference)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Payment not found with reference: "
                                        + paymentReference
                        ));
    }

    // GET BY ORDER
    public Payment getPaymentByOrderNumber(
            String orderNumber) {

        return paymentRepository
                .findByOrderNumber(orderNumber)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Payment not found for order: "
                                        + orderNumber
                        ));
    }

    // GET BY STATUS
    public List<Payment> getPaymentsByStatus(
            PaymentStatus status) {

        return paymentRepository.findByStatus(status);
    }

    // REFUND
    @Transactional
    public Payment refundPayment(Long id) {

        Payment payment = getPaymentById(id);

        if (payment.getStatus() != PaymentStatus.SUCCESS) {

            throw new PaymentFailedException(
                    "Only successful payments can be refunded"
            );
        }

        payment.setStatus(
                PaymentStatus.REFUND_PENDING
        );

        paymentRepository.save(payment);

        // Mock refund processing
        payment.setStatus(
                PaymentStatus.REFUNDED
        );

        return paymentRepository.save(payment);
    }

    // GENERATE PAYMENT REFERENCE
    private String generatePaymentReference() {

        return "PAY-" +
                UUID.randomUUID()
                        .toString()
                        .substring(0, 8)
                        .toUpperCase();
    }
}