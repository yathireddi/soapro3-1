package com.soapro.auth.controller;

import com.soapro.auth.dto.UserManagementDto;
import com.soapro.auth.service.UserManagementService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserManagementController {
    private final UserManagementService service;
    public UserManagementController(UserManagementService service) { this.service = service; }
    private void requireAdmin(String role, String gatewayAuth) {
        if (!"soapro-gateway-verified-token".equals(gatewayAuth)) throw new org.springframework.web.server.ResponseStatusException(HttpStatus.UNAUTHORIZED, "Request must pass through the API Gateway");
        if (!"ROLE_ADMIN".equals(role) && !"ADMIN".equals(role)) throw new org.springframework.web.server.ResponseStatusException(HttpStatus.FORBIDDEN, "Admin role required");
    }
    @GetMapping public ResponseEntity<List<UserManagementDto>> getUsers(@RequestHeader(value="X-User-Role", required=false) String role, @RequestHeader(value="X-Gateway-Auth", required=false) String gatewayAuth) { requireAdmin(role, gatewayAuth); return ResponseEntity.ok(service.getAllUsers()); }
    @GetMapping("/{id}") public ResponseEntity<UserManagementDto> getUser(@PathVariable Long id, @RequestHeader(value="X-User-Role", required=false) String role, @RequestHeader(value="X-Gateway-Auth", required=false) String gatewayAuth) { requireAdmin(role, gatewayAuth); return ResponseEntity.ok(service.getUser(id)); }
    @PostMapping public ResponseEntity<UserManagementDto> createUser(@RequestBody UserManagementDto dto, @RequestHeader(value="X-User-Role", required=false) String role, @RequestHeader(value="X-Gateway-Auth", required=false) String gatewayAuth) { requireAdmin(role, gatewayAuth); return ResponseEntity.status(HttpStatus.CREATED).body(service.createUser(dto)); }
    @PutMapping("/{id}") public ResponseEntity<UserManagementDto> updateUser(@PathVariable Long id, @RequestBody UserManagementDto dto, @RequestHeader(value="X-User-Role", required=false) String role, @RequestHeader(value="X-Gateway-Auth", required=false) String gatewayAuth) { requireAdmin(role, gatewayAuth); return ResponseEntity.ok(service.updateUser(id, dto)); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> deleteUser(@PathVariable Long id, @RequestHeader(value="X-User-Role", required=false) String role, @RequestHeader(value="X-Gateway-Auth", required=false) String gatewayAuth) { requireAdmin(role, gatewayAuth); service.deleteUser(id); return ResponseEntity.noContent().build(); }
}
