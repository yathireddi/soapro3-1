package com.soapro.payment.service;

import com.soapro.payment.client.EnrollmentClient;
import com.soapro.payment.dto.EnrollmentDto;
import com.soapro.payment.dto.PaymentRequest;
import com.soapro.payment.dto.PaymentResponse;
import com.soapro.payment.entity.Payment;
import com.soapro.payment.exception.DuplicatePaymentException;
import com.soapro.payment.exception.InvalidPaymentException;
import com.soapro.payment.exception.ServiceUnavailableException;
import com.soapro.payment.exception.UnauthorizedPaymentException;
import com.soapro.payment.repository.PaymentRepository;
import feign.FeignException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    private final PaymentRepository paymentRepository;
    private final EnrollmentClient enrollmentClient;

    @Autowired
    public PaymentService(PaymentRepository paymentRepository, EnrollmentClient enrollmentClient) {
        this.paymentRepository = paymentRepository;
        this.enrollmentClient = enrollmentClient;
    }

    @Transactional(noRollbackFor = ServiceUnavailableException.class)
    public PaymentResponse processPayment(PaymentRequest request, Long authenticatedUserId, String userRole) {
        if (authenticatedUserId == null) {
            throw new UnauthorizedPaymentException("Authentication required. Missing user identity.");
        }

        // 1. Mandatory Idempotency Key Validation
        if (request.getIdempotencyKey() == null || request.getIdempotencyKey().trim().isEmpty()) {
            throw new InvalidPaymentException("Idempotency key is required for payment creation");
        }
        String idempotencyKey = request.getIdempotencyKey().trim();

        // 2. Fetch and Verify Enrollment
        EnrollmentDto enrollment;
        try {
            enrollment = enrollmentClient.getEnrollmentById(request.getEnrollmentId(), String.valueOf(authenticatedUserId), userRole);
        } catch (FeignException.Forbidden ex) {
            log.warn("Access denied for user {} to enrollment ID {}: status 403", authenticatedUserId, request.getEnrollmentId());
            throw new UnauthorizedPaymentException("Access denied. You can only pay for your own enrollment.");
        } catch (FeignException.Unauthorized ex) {
            log.warn("Unauthorized access when retrieving enrollment ID {}: status 401", request.getEnrollmentId());
            throw new UnauthorizedPaymentException("Authentication required. Missing user identity.");
        } catch (FeignException.NotFound ex) {
            log.warn("Enrollment ID {} not found: status 404", request.getEnrollmentId());
            throw new InvalidPaymentException("Enrollment ID " + request.getEnrollmentId() + " not found");
        } catch (FeignException.BadRequest ex) {
            log.warn("Bad request retrieving enrollment ID {}: status 400", request.getEnrollmentId());
            throw new InvalidPaymentException("Invalid enrollment data for enrollment ID " + request.getEnrollmentId());
        } catch (FeignException ex) {
            log.error("Downstream Enrollment Service error: status={}, message={}", ex.status(), ex.getMessage(), ex);
            throw new ServiceUnavailableException("Enrollment Service is unavailable or enrollment record cannot be retrieved");
        } catch (Exception e) {
            log.error("Failed to communicate with Enrollment Service: message={}", e.getMessage(), e);
            throw new ServiceUnavailableException("Enrollment Service is unavailable or enrollment record cannot be retrieved");
        }

        if (enrollment == null) {
            throw new InvalidPaymentException("Enrollment ID " + request.getEnrollmentId() + " not found");
        }

        // 3. Ownership Verification (MUST happen before returning any idempotency results)
        if (!authenticatedUserId.equals(enrollment.getStudentId())
                && (userRole == null || !userRole.contains("ADMIN"))) {
            throw new UnauthorizedPaymentException("Access denied. You can only pay for your own enrollment.");
        }

        // 4. Idempotency Check with Parameter Fingerprint Validation
        Optional<Payment> existingByIdempotency = paymentRepository.findByIdempotencyKey(idempotencyKey);
        if (existingByIdempotency.isPresent()) {
            Payment existing = existingByIdempotency.get();
            if (!existing.getEnrollmentId().equals(request.getEnrollmentId())
                    || existing.getAmount().compareTo(request.getAmount()) != 0) {
                throw new InvalidPaymentException("Idempotency key reuse violation: Key already used with different enrollment ID or amount.");
            }
            return mapToResponse(existing, "Idempotent payment retrieved successfully (duplicate submission).");
        }

        // 5. Prevent Duplicate Payment for the same enrollment
        if (paymentRepository.existsByEnrollmentId(request.getEnrollmentId())) {
            throw new DuplicatePaymentException("Payment already processed for enrollment ID " + request.getEnrollmentId());
        }

        // 6. Enrollment Status Verification
        if ("COMPLETED".equalsIgnoreCase(enrollment.getStatus())) {
            throw new DuplicatePaymentException("Enrollment ID " + request.getEnrollmentId() + " is already paid and completed");
        }
        if ("CANCELLED".equalsIgnoreCase(enrollment.getStatus())) {
            throw new InvalidPaymentException("Enrollment ID " + request.getEnrollmentId() + " has been cancelled");
        }

        // 7. Server-side Fee Validation: submitted amount must strictly match course fee
        BigDecimal expectedPrice = enrollment.getCoursePrice();
        if (expectedPrice != null && expectedPrice.compareTo(BigDecimal.ZERO) > 0) {
            if (request.getAmount() == null || request.getAmount().compareTo(expectedPrice) != 0) {
                throw new InvalidPaymentException("Payment amount mismatch. Required course fee is " + expectedPrice + ", but provided: " + request.getAmount());
            }
        }

        String transactionId = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        Payment payment = Payment.builder()
                .enrollmentId(request.getEnrollmentId())
                .amount(request.getAmount())
                .paymentMethod(request.getPaymentMethod() != null ? request.getPaymentMethod() : "CREDIT_CARD")
                .transactionId(transactionId)
                .idempotencyKey(idempotencyKey)
                .status("SUCCESS")
                .build();

        Payment saved = paymentRepository.save(payment);

        // 8. Inter-service call to Enrollment Service with internal trust header & recovery logic
        try {
            enrollmentClient.updateStatus(request.getEnrollmentId(), "COMPLETED", "payment-service");
        } catch (Exception e) {
            log.error("Downstream enrollment status update failed for enrollment ID {}: {}", request.getEnrollmentId(), e.getMessage(), e);
            saved.setStatus("FAILED");
            paymentRepository.save(saved);
            throw new ServiceUnavailableException("Payment recorded but downstream enrollment status update failed. Transaction marked FAILED for consistency.");
        }

        return mapToResponse(saved, "Payment processed successfully. Enrollment status updated to COMPLETED.");
    }

    public PaymentResponse getPaymentById(Long id, Long authenticatedUserId, String userRole) {
        if (authenticatedUserId == null) {
            throw new UnauthorizedPaymentException("Authentication required. Missing user identity.");
        }

        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new InvalidPaymentException("Payment ID " + id + " not found"));

        // Fail-Closed: Verify ownership through enrollment check
        if (userRole == null || !userRole.contains("ADMIN")) {
            EnrollmentDto enrollment;
            try {
                enrollment = enrollmentClient.getEnrollmentById(payment.getEnrollmentId(), String.valueOf(authenticatedUserId), userRole);
            } catch (FeignException.Forbidden | FeignException.Unauthorized ex) {
                log.warn("Access denied for user {} to view payment ID {}: status {}", authenticatedUserId, id, ex.status());
                throw new UnauthorizedPaymentException("Access denied. You can only view your own payment records.");
            } catch (FeignException.NotFound ex) {
                log.warn("Enrollment ID {} not found for payment ID {}", payment.getEnrollmentId(), id);
                throw new InvalidPaymentException("Enrollment ID " + payment.getEnrollmentId() + " not found");
            } catch (FeignException ex) {
                log.error("Downstream Enrollment Service error during payment {} verification: status={}", id, ex.status(), ex);
                throw new ServiceUnavailableException("Unable to verify payment ownership: Enrollment Service is unavailable");
            } catch (Exception e) {
                log.error("Unexpected error during payment {} verification: {}", id, e.getMessage(), e);
                // Fail-Closed: Do NOT disclose payment details if Enrollment Service is unavailable
                throw new ServiceUnavailableException("Unable to verify payment ownership: Enrollment Service is unavailable");
            }

            if (enrollment == null || !authenticatedUserId.equals(enrollment.getStudentId())) {
                throw new UnauthorizedPaymentException("Access denied. You can only view your own payment records.");
            }
        }

        return mapToResponse(payment, "Payment details retrieved successfully");
    }

    private PaymentResponse mapToResponse(Payment payment, String message) {
        return PaymentResponse.builder()
                .id(payment.getId())
                .enrollmentId(payment.getEnrollmentId())
                .amount(payment.getAmount())
                .paymentMethod(payment.getPaymentMethod())
                .transactionId(payment.getTransactionId())
                .status(payment.getStatus())
                .paymentDate(payment.getPaymentDate())
                .message(message)
                .build();
    }
}
