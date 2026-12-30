package com.sipkart.auth.controller;

import com.sipkart.auth.dto.AuthDtos.AuthResponse;
import com.sipkart.auth.dto.AuthDtos.LoginRequest;
import com.sipkart.auth.dto.AuthDtos.OtpRequest;
import com.sipkart.auth.dto.AuthDtos.OtpRequestResponse;
import com.sipkart.auth.dto.AuthDtos.OtpVerifyRequest;
import com.sipkart.auth.dto.AuthDtos.OtpVerifyResult;
import com.sipkart.auth.dto.AuthDtos.RegisterRequest;
import com.sipkart.auth.dto.AuthDtos.UserSummary;
import com.sipkart.auth.service.AuthService;
import com.sipkart.common.response.ApiResponse;
import com.sipkart.security.UserPrincipal;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(
            @Valid @RequestBody RegisterRequest request,
            HttpServletRequest httpRequest) {
        AuthResponse response = authService.register(request, httpRequest.getRemoteAddr());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Account registered successfully", response));
    }

    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest) {
        return ApiResponse.ok(
                "Login successful",
                authService.login(request, httpRequest.getRemoteAddr()));
    }

    @PostMapping("/otp/request")
    public ApiResponse<OtpRequestResponse> requestOtp(@Valid @RequestBody OtpRequest request) {
        return ApiResponse.ok("OTP generated", authService.requestOtp(request));
    }

    @PostMapping("/otp/verify")
    public ApiResponse<OtpVerifyResult> verifyOtp(
            @Valid @RequestBody OtpVerifyRequest request,
            HttpServletRequest httpRequest) {
        return ApiResponse.ok(
                "OTP verification processed",
                authService.verifyOtp(request, httpRequest.getRemoteAddr()));
    }

    @GetMapping("/me")
    public ApiResponse<UserSummary> me(@AuthenticationPrincipal UserPrincipal principal) {
        return ApiResponse.ok("Current user fetched", authService.getCurrentUser(principal.getUserId()));
    }
}
