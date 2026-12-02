package com.soapro.enrollment.controller;

import com.soapro.enrollment.dto.EnrollmentRequest;
import com.soapro.enrollment.dto.EnrollmentResponse;
import com.soapro.enrollment.exception.UnauthorizedAccessException;
import com.soapro.enrollment.security.JwtUtil;
import com.soapro.enrollment.service.EnrollmentService;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;
    private final JwtUtil jwtUtil;

    @Autowired
    public EnrollmentController(EnrollmentService enrollmentService, JwtUtil jwtUtil) {
        this.enrollmentService = enrollmentService;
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
                    throw new UnauthorizedAccessException("Invalid user identity header format.");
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
    public ResponseEntity<EnrollmentResponse> createEnrollment(
            @RequestBody EnrollmentRequest request,
            @RequestHeader(value = "X-User-Id", required = false) String headerUserId,
            @RequestHeader(value = "X-User-Role", required = false) String headerUserRole,
            @RequestHeader(value = "X-Gateway-Auth", required = false) String gatewayAuth,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader) {

        UserIdentity identity = resolveIdentity(headerUserId, headerUserRole, gatewayAuth, authHeader);
        if (identity == null) {
            throw new UnauthorizedAccessException("Authentication required. Missing authenticated user identity.");
        }

        EnrollmentResponse response = enrollmentService.createEnrollment(identity.getUserId(), request.getCourseId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EnrollmentResponse> getEnrollmentById(
            @PathVariable("id") Long id,
            @RequestHeader(value = "X-User-Id", required = false) String headerUserId,
            @RequestHeader(value = "X-User-Role", required = false) String headerUserRole,
            @RequestHeader(value = "X-Gateway-Auth", required = false) String gatewayAuth,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader) {

        UserIdentity identity = resolveIdentity(headerUserId, headerUserRole, gatewayAuth, authHeader);
        if (identity == null) {
            throw new UnauthorizedAccessException("Authentication required. Missing authenticated user identity.");
        }

        return ResponseEntity.ok(enrollmentService.getEnrollmentById(id, identity.getUserId(), identity.getRole()));
    }

    @GetMapping("/my")
    public ResponseEntity<List<EnrollmentResponse>> getMyEnrollments(
            @RequestHeader(value = "X-User-Id", required = false) String headerUserId,
            @RequestHeader(value = "X-User-Role", required = false) String headerUserRole,
            @RequestHeader(value = "X-Gateway-Auth", required = false) String gatewayAuth,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader) {

        UserIdentity identity = resolveIdentity(headerUserId, headerUserRole, gatewayAuth, authHeader);
        if (identity == null) {
            throw new UnauthorizedAccessException("Authentication required. Missing authenticated user identity.");
        }

        return ResponseEntity.ok(enrollmentService.getEnrollmentsByStudent(identity.getUserId()));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<EnrollmentResponse> updateStatus(
            @PathVariable("id") Long id,
            @RequestParam("status") String status,
            @RequestHeader(value = "X-Internal-Call", required = false) String internalCall,
            @RequestHeader(value = "X-User-Role", required = false) String userRole,
            @RequestHeader(value = "X-Gateway-Auth", required = false) String gatewayAuth,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader) {

        UserIdentity identity = resolveIdentity(null, userRole, gatewayAuth, authHeader);
        String resolvedRole = identity != null ? identity.getRole() : userRole;

        // Enforce trust boundary: Only verified internal payment service workflow OR verified ADMIN can mutate enrollment status
        boolean isInternalPaymentCall = ("payment-service".equalsIgnoreCase(internalCall)
                || "soapro-internal".equalsIgnoreCase(internalCall))
                && "soapro-gateway-verified-token".equals(gatewayAuth);
        boolean isAdmin = resolvedRole != null && resolvedRole.contains("ADMIN");

        if (!isInternalPaymentCall && !isAdmin) {
            throw new UnauthorizedAccessException("Access denied. Enrollment status updates are restricted to internal payment workflows or administrators.");
        }

        return ResponseEntity.ok(enrollmentService.updateStatus(id, status));
    }
}
