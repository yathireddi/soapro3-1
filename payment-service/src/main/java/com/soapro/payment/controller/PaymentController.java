package com.soapro.payment.controller;

import com.soapro.payment.dto.PaymentRequest;
import com.soapro.payment.dto.PaymentResponse;
import com.soapro.payment.exception.UnauthorizedPaymentException;
import com.soapro.payment.security.JwtUtil;
import com.soapro.payment.service.PaymentService;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;
    private final JwtUtil jwtUtil;

    @Autowired
    public PaymentController(PaymentService paymentService, JwtUtil jwtUtil) {
        this.paymentService = paymentService;
        this.jwtUtil = jwtUtil;
    }

    public static class UserIdentity {
        private final Long userId;
        private final String role;

        public UserIdentity(Long userId, String role) {
            this.userId = userId;
            this.role = role;
        }

        public Long getUserId() {
            return userId;
        }

        public String getRole() {
            return role;
        }
    }

    private UserIdentity resolveIdentity(String headerUserId, String headerUserRole, String gatewayAuth, String authHeader) {
        // 1. Trusted API Gateway / Inter-Service Propagation
        if ("soapro-gateway-verified-token".equals(gatewayAuth)) {
            if (headerUserId != null && !headerUserId.trim().isEmpty()) {
                try {
                    Long userId = Long.parseLong(headerUserId.trim());
                    String role = (headerUserRole != null && !headerUserRole.trim().isEmpty()) ? headerUserRole.trim() : "ROLE_STUDENT";
                    return new UserIdentity(userId, role);
                } catch (NumberFormatException e) {
                    throw new UnauthorizedPaymentException("Invalid user identity header format.");
                }
            }
        }

        // 2. Direct Service Access with Bearer JWT
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7).trim();
            try {
                jwtUtil.validateToken(token);
                Claims claims = jwtUtil.getClaims(token);
                Object userIdObj = claims.get("userId");
                if (userIdObj != null) {
                    Long userId = Long.parseLong(String.valueOf(userIdObj));
                    String role = String.valueOf(claims.getOrDefault("role", "ROLE_STUDENT"));
                    return new UserIdentity(userId, role);
                }
            } catch (Exception ignored) {
            }
        }

        // Direct unverified call attempting to spoof identity without gateway token or valid JWT is rejected
        return null;
    }

    @PostMapping
    public ResponseEntity<PaymentResponse> processPayment(
            @RequestBody PaymentRequest request,
            @RequestHeader(value = "X-User-Id", required = false) String headerUserId,
            @RequestHeader(value = "X-User-Role", required = false) String headerUserRole,
            @RequestHeader(value = "X-Gateway-Auth", required = false) String gatewayAuth,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader) {

        UserIdentity identity = resolveIdentity(headerUserId, headerUserRole, gatewayAuth, authHeader);
        if (identity == null) {
            throw new UnauthorizedPaymentException("Authentication required. Missing user identity.");
        }

        PaymentResponse response = paymentService.processPayment(request, identity.getUserId(), identity.getRole());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PaymentResponse> getPaymentById(
            @PathVariable("id") Long id,
            @RequestHeader(value = "X-User-Id", required = false) String headerUserId,
            @RequestHeader(value = "X-User-Role", required = false) String headerUserRole,
            @RequestHeader(value = "X-Gateway-Auth", required = false) String gatewayAuth,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader) {

        UserIdentity identity = resolveIdentity(headerUserId, headerUserRole, gatewayAuth, authHeader);
        if (identity == null) {
            throw new UnauthorizedPaymentException("Authentication required. Missing user identity.");
        }

        return ResponseEntity.ok(paymentService.getPaymentById(id, identity.getUserId(), identity.getRole()));
    }
}
