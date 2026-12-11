package EmployeeManagementSystem.controller;

import EmployeeManagementSystem.dto.ApiErrorResponse;
import EmployeeManagementSystem.dto.AuthResponse;
import EmployeeManagementSystem.dto.LoginRequest;
import EmployeeManagementSystem.security.CustomUserDetails;
import EmployeeManagementSystem.security.JwtService;
import jakarta.validation.Valid;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Authentication endpoints for issuing JWT access tokens.
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    request.getIdentifier().trim(),
                    request.getPassword()));

            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
            String token = jwtService.generateToken(userDetails);

            AuthResponse response = AuthResponse.builder()
                .accessToken(token)
                .tokenType("Bearer")
                .userId(userDetails.getUserId())
                .username(userDetails.getUsername())
                .email(userDetails.getEmail())
                .accountStatus(userDetails.getAccountStatus())
                .roles(userDetails.getRoleNames())
                .build();

            return ResponseEntity.ok(response);
        } catch (DisabledException | LockedException ex) {
            return buildErrorResponse(
                HttpStatus.FORBIDDEN,
                "Account is inactive or locked. Please contact an administrator.");
        } catch (AuthenticationException ex) {
            return buildErrorResponse(
                HttpStatus.UNAUTHORIZED,
                "Invalid username/email or password");
        }
    }

    private ResponseEntity<ApiErrorResponse> buildErrorResponse(HttpStatus status, String message) {
        ApiErrorResponse errorResponse = ApiErrorResponse.builder()
            .timestamp(Instant.now())
            .status(status.value())
            .error(status.getReasonPhrase())
            .message(message)
            .build();
        return ResponseEntity.status(status).body(errorResponse);
    }
}
