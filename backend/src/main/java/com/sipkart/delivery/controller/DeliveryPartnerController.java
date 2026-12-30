package com.sipkart.delivery.controller;

import com.sipkart.auth.entity.UserEntity;
import com.sipkart.auth.service.AuditLogService;
import com.sipkart.common.enums.PartnerAvailabilityStatus;
import com.sipkart.common.enums.PartnerVerificationStatus;
import com.sipkart.common.exception.ResourceNotFoundException;
import com.sipkart.common.response.ApiResponse;
import com.sipkart.compliance.ComplianceGuard;
import com.sipkart.delivery.entity.DeliveryPartnerEntity;
import com.sipkart.delivery.repository.DeliveryPartnerRepository;
import com.sipkart.security.UserPrincipal;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/partner")
@PreAuthorize("hasRole('DELIVERY_PARTNER')")
public class DeliveryPartnerController {

    private final DeliveryPartnerRepository deliveryPartnerRepository;
    private final ComplianceGuard complianceGuard;
    private final AuditLogService auditLogService;

    public DeliveryPartnerController(
            DeliveryPartnerRepository deliveryPartnerRepository,
            ComplianceGuard complianceGuard,
            AuditLogService auditLogService) {
        this.deliveryPartnerRepository = deliveryPartnerRepository;
        this.complianceGuard = complianceGuard;
        this.auditLogService = auditLogService;
    }

    @GetMapping("/overview")
    @Transactional(readOnly = true)
    public ApiResponse<PartnerOverviewResponse> getOverview(@AuthenticationPrincipal UserPrincipal principal) {
        DeliveryPartnerEntity partner = deliveryPartnerRepository
                .findByUserIdWithUser(principal.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Delivery partner profile not found"));
        return ApiResponse.ok("Delivery partner overview fetched", toResponse(partner));
    }

    @PutMapping("/profile")
    @Transactional
    public ApiResponse<PartnerOverviewResponse> updateProfile(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody UpdatePartnerProfileRequest request,
            HttpServletRequest httpRequest) {
        DeliveryPartnerEntity partner = deliveryPartnerRepository
                .findByUserIdWithUser(principal.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Delivery partner profile not found"));

        partner.setVehicleType(request.vehicleType() != null ? request.vehicleType().trim() : null);
        partner.setVehicleNumber(request.vehicleNumber() != null ? request.vehicleNumber().trim().toUpperCase() : null);
        partner.setLicenseNumber(request.licenseNumber() != null ? request.licenseNumber().trim().toUpperCase() : null);
        partner = deliveryPartnerRepository.save(partner);

        auditLogService.record(
                principal.getUserId(),
                "DELIVERY_PARTNER",
                partner.getId().toString(),
                "PARTNER_VEHICLE_UPDATED",
                "Updated vehicle & license metadata (awaiting admin verification)",
                httpRequest.getRemoteAddr());

        return ApiResponse.ok("Partner profile updated", toResponse(partner));
    }

    private PartnerOverviewResponse toResponse(DeliveryPartnerEntity partner) {
        UserEntity user = partner.getUser();
        return new PartnerOverviewResponse(
                partner.getId(),
                user.getId(),
                user.getFullName(),
                user.getMobile(),
                partner.getVehicleType(),
                partner.getVehicleNumber(),
                partner.getLicenseNumber(),
                partner.getVerificationStatus(),
                partner.getAvailabilityStatus(),
                complianceGuard.isSimulationMode(),
                complianceGuard.isRealCommerceEnabled(),
                complianceGuard.getLegalLockMessage(),
                partner.getUpdatedAt()
        );
    }

    public record UpdatePartnerProfileRequest(
            @Size(max = 40) String vehicleType,
            @Size(max = 40) String vehicleNumber,
            @Size(max = 80) String licenseNumber
    ) {
    }

    public record PartnerOverviewResponse(
            Long partnerId,
            Long userId,
            String fullName,
            String mobile,
            String vehicleType,
            String vehicleNumber,
            String licenseNumber,
            PartnerVerificationStatus verificationStatus,
            PartnerAvailabilityStatus availabilityStatus,
            boolean simulationMode,
            boolean realCommerceEnabled,
            String legalNotice,
            Instant updatedAt
    ) {
    }
}
