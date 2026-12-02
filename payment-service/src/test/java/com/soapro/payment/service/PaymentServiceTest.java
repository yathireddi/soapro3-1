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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private EnrollmentClient enrollmentClient;

    @InjectMocks
    private PaymentService paymentService;

    private EnrollmentDto sampleEnrollment;
    private Payment samplePayment;

    @BeforeEach
    void setUp() {
        sampleEnrollment = new EnrollmentDto(
                10L, 5L, 1L, "CS101", "Distributed Systems",
                new BigDecimal("299.99"), "PENDING_PAYMENT", LocalDateTime.now()
        );

        samplePayment = Payment.builder()
                .id(100L)
                .enrollmentId(10L)
                .amount(new BigDecimal("299.99"))
                .paymentMethod("CREDIT_CARD")
                .transactionId("TXN-12345678")
                .idempotencyKey("KEY-ABC-123")
                .status("SUCCESS")
                .paymentDate(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("Process Payment - Success Scenario with Fee Validation")
    void processPayment_Success() {
        PaymentRequest request = new PaymentRequest(10L, new BigDecimal("299.99"), "CREDIT_CARD", "KEY-ABC-123");

        when(enrollmentClient.getEnrollmentById(10L, "5", "ROLE_STUDENT")).thenReturn(sampleEnrollment);
        when(paymentRepository.findByIdempotencyKey("KEY-ABC-123")).thenReturn(Optional.empty());
        when(paymentRepository.existsByEnrollmentId(10L)).thenReturn(false);
        when(paymentRepository.save(any(Payment.class))).thenReturn(samplePayment);

        PaymentResponse response = paymentService.processPayment(request, 5L, "ROLE_STUDENT");

        assertNotNull(response);
        assertEquals(100L, response.getId());
        assertEquals("SUCCESS", response.getStatus());
        assertEquals(new BigDecimal("299.99"), response.getAmount());
        verify(enrollmentClient, times(1)).updateStatus(10L, "COMPLETED", "payment-service");
        verify(paymentRepository, times(1)).save(any(Payment.class));
    }

    @Test
    @DisplayName("Process Payment - Missing Idempotency Key Throws Exception")
    void processPayment_MissingIdempotencyKey_ThrowsException() {
        PaymentRequest request = new PaymentRequest(10L, new BigDecimal("299.99"), "CREDIT_CARD", "");

        assertThrows(InvalidPaymentException.class, () -> paymentService.processPayment(request, 5L, "ROLE_STUDENT"));
    }

    @Test
    @DisplayName("Process Payment - Missing Authenticated Identity Throws Unauthorized")
    void processPayment_MissingAuthIdentity_ThrowsUnauthorized() {
        PaymentRequest request = new PaymentRequest(10L, new BigDecimal("299.99"), "CREDIT_CARD", "KEY-ABC-123");

        assertThrows(UnauthorizedPaymentException.class, () -> paymentService.processPayment(request, null, "ROLE_STUDENT"));
    }

    @Test
    @DisplayName("Process Payment - Fee Mismatch Throws InvalidPaymentException")
    void processPayment_FeeMismatch_ThrowsException() {
        // Attempting to pay 50.00 instead of 299.99
        PaymentRequest request = new PaymentRequest(10L, new BigDecimal("50.00"), "CREDIT_CARD", "KEY-ABC-123");

        when(enrollmentClient.getEnrollmentById(10L, "5", "ROLE_STUDENT")).thenReturn(sampleEnrollment);
        when(paymentRepository.findByIdempotencyKey("KEY-ABC-123")).thenReturn(Optional.empty());
        when(paymentRepository.existsByEnrollmentId(10L)).thenReturn(false);

        assertThrows(InvalidPaymentException.class, () -> paymentService.processPayment(request, 5L, "ROLE_STUDENT"));
        verify(paymentRepository, never()).save(any(Payment.class));
        verify(enrollmentClient, never()).updateStatus(anyLong(), anyString(), anyString());
    }

    @Test
    @DisplayName("Process Payment - Ownership Denied Throws UnauthorizedPaymentException")
    void processPayment_OwnershipDenied_ThrowsException() {
        PaymentRequest request = new PaymentRequest(10L, new BigDecimal("299.99"), "CREDIT_CARD", "KEY-ABC-123");

        when(enrollmentClient.getEnrollmentById(10L, "999", "ROLE_STUDENT")).thenReturn(sampleEnrollment);

        // Authenticated user 999 attempting to pay for user 5's enrollment
        assertThrows(UnauthorizedPaymentException.class, () -> paymentService.processPayment(request, 999L, "ROLE_STUDENT"));
        verify(paymentRepository, never()).save(any(Payment.class));
    }

    @Test
    @DisplayName("Process Payment - Idempotent Submission Returns Existing Payment")
    void processPayment_Idempotent_ReturnsExistingReceipt() {
        PaymentRequest request = new PaymentRequest(10L, new BigDecimal("299.99"), "CREDIT_CARD", "KEY-ABC-123");

        when(enrollmentClient.getEnrollmentById(10L, "5", "ROLE_STUDENT")).thenReturn(sampleEnrollment);
        when(paymentRepository.findByIdempotencyKey("KEY-ABC-123")).thenReturn(Optional.of(samplePayment));

        PaymentResponse response = paymentService.processPayment(request, 5L, "ROLE_STUDENT");

        assertNotNull(response);
        assertEquals("TXN-12345678", response.getTransactionId());
        // Verify no duplicate save or Feign update occurred
        verify(paymentRepository, never()).save(any(Payment.class));
        verify(enrollmentClient, never()).updateStatus(anyLong(), anyString(), anyString());
    }

    @Test
    @DisplayName("Process Payment - Idempotency Key Reuse Mismatched Parameters Throws Exception")
    void processPayment_IdempotencyMismatch_ThrowsException() {
        // Same key, but different amount (e.g. 199.99 instead of original 299.99)
        PaymentRequest request = new PaymentRequest(10L, new BigDecimal("199.99"), "CREDIT_CARD", "KEY-ABC-123");

        when(enrollmentClient.getEnrollmentById(10L, "5", "ROLE_STUDENT")).thenReturn(sampleEnrollment);
        when(paymentRepository.findByIdempotencyKey("KEY-ABC-123")).thenReturn(Optional.of(samplePayment));

        assertThrows(InvalidPaymentException.class, () -> paymentService.processPayment(request, 5L, "ROLE_STUDENT"));
    }

    @Test
    @DisplayName("Process Payment - Duplicate Enrollment Payment Throws DuplicatePaymentException")
    void processPayment_DuplicateEnrollment_ThrowsException() {
        PaymentRequest request = new PaymentRequest(10L, new BigDecimal("299.99"), "CREDIT_CARD", "KEY-DIFF-999");

        when(enrollmentClient.getEnrollmentById(10L, "5", "ROLE_STUDENT")).thenReturn(sampleEnrollment);
        when(paymentRepository.findByIdempotencyKey("KEY-DIFF-999")).thenReturn(Optional.empty());
        when(paymentRepository.existsByEnrollmentId(10L)).thenReturn(true);

        assertThrows(DuplicatePaymentException.class, () -> paymentService.processPayment(request, 5L, "ROLE_STUDENT"));
    }

    @Test
    @DisplayName("Process Payment - Downstream Enrollment Status Failure Marks Payment Failed")
    void processPayment_DownstreamFailure_MarksPaymentFailed() {
        PaymentRequest request = new PaymentRequest(10L, new BigDecimal("299.99"), "CREDIT_CARD", "KEY-ABC-123");

        when(enrollmentClient.getEnrollmentById(10L, "5", "ROLE_STUDENT")).thenReturn(sampleEnrollment);
        when(paymentRepository.findByIdempotencyKey("KEY-ABC-123")).thenReturn(Optional.empty());
        when(paymentRepository.existsByEnrollmentId(10L)).thenReturn(false);
        when(paymentRepository.save(any(Payment.class))).thenReturn(samplePayment);
        doThrow(new RuntimeException("Enrollment service down"))
                .when(enrollmentClient).updateStatus(10L, "COMPLETED", "payment-service");

        assertThrows(ServiceUnavailableException.class, () -> paymentService.processPayment(request, 5L, "ROLE_STUDENT"));
        assertEquals("FAILED", samplePayment.getStatus());
        verify(paymentRepository, times(2)).save(any(Payment.class));
    }

    @Test
    @DisplayName("Get Payment - Fail Closed When Enrollment Service Unavailable")
    void getPaymentById_FailClosedWhenServiceDown() {
        when(paymentRepository.findById(100L)).thenReturn(Optional.of(samplePayment));
        when(enrollmentClient.getEnrollmentById(10L, "5", "ROLE_STUDENT")).thenThrow(new RuntimeException("Connection refused"));

        assertThrows(ServiceUnavailableException.class, () -> paymentService.getPaymentById(100L, 5L, "ROLE_STUDENT"));
    }

    @Test
    @DisplayName("Process Payment - Feign Forbidden from Enrollment Service Throws UnauthorizedPaymentException")
    void processPayment_FeignForbidden_ThrowsUnauthorized() {
        PaymentRequest request = new PaymentRequest(10L, new BigDecimal("299.99"), "CREDIT_CARD", "KEY-ABC-123");
        feign.Request feignReq = feign.Request.create(feign.Request.HttpMethod.GET, "/api/enrollments/10", java.util.Collections.emptyMap(), null, java.nio.charset.StandardCharsets.UTF_8, null);
        when(enrollmentClient.getEnrollmentById(10L, "5", "ROLE_STUDENT"))
                .thenThrow(new feign.FeignException.Forbidden("Access denied", feignReq, null, null));

        UnauthorizedPaymentException ex = assertThrows(UnauthorizedPaymentException.class, () -> paymentService.processPayment(request, 5L, "ROLE_STUDENT"));
        assertEquals("Access denied. You can only pay for your own enrollment.", ex.getMessage());
    }

    @Test
    @DisplayName("Process Payment - Feign NotFound from Enrollment Service Throws InvalidPaymentException")
    void processPayment_FeignNotFound_ThrowsInvalidPayment() {
        PaymentRequest request = new PaymentRequest(10L, new BigDecimal("299.99"), "CREDIT_CARD", "KEY-ABC-123");
        feign.Request feignReq = feign.Request.create(feign.Request.HttpMethod.GET, "/api/enrollments/10", java.util.Collections.emptyMap(), null, java.nio.charset.StandardCharsets.UTF_8, null);
        when(enrollmentClient.getEnrollmentById(10L, "5", "ROLE_STUDENT"))
                .thenThrow(new feign.FeignException.NotFound("Not found", feignReq, null, null));

        InvalidPaymentException ex = assertThrows(InvalidPaymentException.class, () -> paymentService.processPayment(request, 5L, "ROLE_STUDENT"));
        assertEquals("Enrollment ID 10 not found", ex.getMessage());
    }

    @Test
    @DisplayName("Get Payment - Feign Forbidden Throws UnauthorizedPaymentException")
    void getPaymentById_FeignForbidden_ThrowsUnauthorized() {
        when(paymentRepository.findById(100L)).thenReturn(Optional.of(samplePayment));
        feign.Request feignReq = feign.Request.create(feign.Request.HttpMethod.GET, "/api/enrollments/10", java.util.Collections.emptyMap(), null, java.nio.charset.StandardCharsets.UTF_8, null);
        when(enrollmentClient.getEnrollmentById(10L, "5", "ROLE_STUDENT"))
                .thenThrow(new feign.FeignException.Forbidden("Access denied", feignReq, null, null));

        UnauthorizedPaymentException ex = assertThrows(UnauthorizedPaymentException.class, () -> paymentService.getPaymentById(100L, 5L, "ROLE_STUDENT"));
        assertEquals("Access denied. You can only view your own payment records.", ex.getMessage());
    }
}
