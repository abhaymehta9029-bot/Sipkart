package com.sipkart.auth.dto;

import com.sipkart.common.enums.AccountStatus;
import com.sipkart.common.enums.OtpPurpose;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public final class AuthDtos {

    private AuthDtos() {
    }

    public record RegisterRequest(
            @NotBlank(message = "Full name is required")
            @Size(min = 2, max = 150, message = "Full name must be between 2 and 150 characters")
            String fullName,

            @NotBlank(message = "Mobile number is required")
            @Pattern(regexp = "^[0-9]{10,15}$", message = "Mobile must contain 10 to 15 digits")
            String mobile,

            @Email(message = "Invalid email format")
            String email,

            @NotBlank(message = "Password is required")
            @Size(min = 8, max = 100, message = "Password must be at least 8 characters")
            String password,

            @NotBlank(message = "Role is required (CUSTOMER, SHOP_OWNER, or DELIVERY_PARTNER)")
            String role,

            LocalDate dateOfBirth
    ) {
    }

    public record LoginRequest(
            @NotBlank(message = "Email or mobile is required")
            String identifier,

            @NotBlank(message = "Password is required")
            String password
    ) {
    }

    public record OtpRequest(
            @NotBlank(message = "Mobile number is required")
            @Pattern(regexp = "^[0-9]{10,15}$", message = "Mobile must contain 10 to 15 digits")
            String mobile,

            @NotNull(message = "OTP purpose is required")
            OtpPurpose purpose
    ) {
    }

    public record OtpVerifyRequest(
            @NotBlank(message = "Mobile number is required")
            @Pattern(regexp = "^[0-9]{10,15}$", message = "Mobile must contain 10 to 15 digits")
            String mobile,

            @NotNull(message = "OTP purpose is required")
            OtpPurpose purpose,

            @NotBlank(message = "OTP code is required")
            @Pattern(regexp = "^[0-9]{6}$", message = "OTP must be a 6-digit code")
            String otp
    ) {
    }

    public record OtpRequestResponse(
            String mobile,
            OtpPurpose purpose,
            Instant expiresAt,
            boolean simulationMode,
            String simulatedOtp,
            String notice
    ) {
    }

    public record UserSummary(
            Long userId,
            String fullName,
            String email,
            String mobile,
            AccountStatus accountStatus,
            boolean mobileVerified,
            boolean emailVerified,
            List<String> roles,
            Instant createdAt
    ) {
    }

    public record AuthResponse(
            String accessToken,
            String tokenType,
            long expiresInSeconds,
            boolean simulationMode,
            boolean realCommerceEnabled,
            UserSummary user
    ) {
    }

    public record OtpVerifyResult(
            boolean verified,
            String message,
            AuthResponse auth
    ) {
    }
}
