package com.sipkart.customer.controller;

import com.sipkart.auth.entity.UserEntity;
import com.sipkart.auth.repository.UserRepository;
import com.sipkart.auth.service.AuditLogService;
import com.sipkart.common.enums.EligibilityStatus;
import com.sipkart.common.enums.VerificationStatus;
import com.sipkart.common.exception.ResourceNotFoundException;
import com.sipkart.common.response.ApiResponse;
import com.sipkart.compliance.ComplianceGuard;
import com.sipkart.customer.entity.CustomerProfileEntity;
import com.sipkart.customer.repository.CustomerProfileRepository;
import com.sipkart.security.UserPrincipal;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.time.LocalDate;
import java.time.Period;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customer")
@PreAuthorize("hasRole('CUSTOMER')")
public class CustomerController {

    private final CustomerProfileRepository customerProfileRepository;
    private final UserRepository userRepository;
    private final ComplianceGuard complianceGuard;
    private final AuditLogService auditLogService;

    public CustomerController(
            CustomerProfileRepository customerProfileRepository,
            UserRepository userRepository,
            ComplianceGuard complianceGuard,
            AuditLogService auditLogService) {
        this.customerProfileRepository = customerProfileRepository;
        this.userRepository = userRepository;
        this.complianceGuard = complianceGuard;
        this.auditLogService = auditLogService;
    }

    @GetMapping("/profile")
    @Transactional(readOnly = true)
    public ApiResponse<CustomerProfileResponse> getProfile(@AuthenticationPrincipal UserPrincipal principal) {
        CustomerProfileEntity profile = customerProfileRepository
                .findByUserIdWithUser(principal.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found"));
        return ApiResponse.ok("Customer profile fetched", toResponse(profile));
    }

    @PutMapping("/profile")
    @Transactional
    public ApiResponse<CustomerProfileResponse> updateProfile(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody UpdateCustomerProfileRequest request,
            HttpServletRequest httpRequest) {
        CustomerProfileEntity profile = customerProfileRepository
                .findByUserIdWithUser(principal.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found"));

        UserEntity user = profile.getUser();
        user.setFullName(request.fullName().trim());
        userRepository.save(user);

        profile.setDateOfBirth(request.dateOfBirth());
        if (request.dateOfBirth() != null) {
            int age = Period.between(request.dateOfBirth(), LocalDate.now()).getYears();
            if (age < 21) {
                profile.setEligibilityStatus(EligibilityStatus.BLOCKED);
            } else if (complianceGuard.isSimulationMode()) {
                profile.setEligibilityStatus(EligibilityStatus.ELIGIBLE_SIMULATED);
            } else {
                profile.setEligibilityStatus(EligibilityStatus.UNVERIFIED);
            }
        }
        profile = customerProfileRepository.save(profile);

        auditLogService.record(
                principal.getUserId(),
                "CUSTOMER_PROFILE",
                profile.getId().toString(),
                "CUSTOMER_PROFILE_UPDATED",
                "Updated customer profile and DOB eligibility check",
                httpRequest.getRemoteAddr());

        return ApiResponse.ok("Customer profile updated", toResponse(profile));
    }

    private CustomerProfileResponse toResponse(CustomerProfileEntity profile) {
        UserEntity user = profile.getUser();
        return new CustomerProfileResponse(
                profile.getId(),
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getMobile(),
                user.isMobileVerified(),
                profile.getDateOfBirth(),
                profile.getVerificationStatus(),
                profile.getEligibilityStatus(),
                complianceGuard.isSimulationMode(),
                complianceGuard.isRealCommerceEnabled(),
                complianceGuard.getLegalLockMessage(),
                profile.getUpdatedAt()
        );
    }

    public record UpdateCustomerProfileRequest(
            @NotBlank(message = "Full name is required")
            @Size(min = 2, max = 150)
            String fullName,
            @Past(message = "Date of birth must be in the past")
            LocalDate dateOfBirth
    ) {
    }

    public record CustomerProfileResponse(
            Long customerId,
            Long userId,
            String fullName,
            String email,
            String mobile,
            boolean mobileVerified,
            LocalDate dateOfBirth,
            VerificationStatus verificationStatus,
            EligibilityStatus eligibilityStatus,
            boolean simulationMode,
            boolean realCommerceEnabled,
            String legalNotice,
            Instant updatedAt
    ) {
    }
}
