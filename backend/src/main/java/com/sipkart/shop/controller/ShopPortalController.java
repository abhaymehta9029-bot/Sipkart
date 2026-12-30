package com.sipkart.shop.controller;

import com.sipkart.common.response.ApiResponse;
import com.sipkart.compliance.ComplianceGuard;
import com.sipkart.security.UserPrincipal;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/shop")
@PreAuthorize("hasRole('SHOP_OWNER')")
public class ShopPortalController {

    private final ComplianceGuard complianceGuard;

    public ShopPortalController(ComplianceGuard complianceGuard) {
        this.complianceGuard = complianceGuard;
    }

    @GetMapping("/overview")
    public ApiResponse<ShopPortalOverview> getOverview(@AuthenticationPrincipal UserPrincipal principal) {
        ShopPortalOverview overview = new ShopPortalOverview(
                principal.getUserId(),
                principal.getFullName(),
                principal.getMobile(),
                "PENDING_PHASE_4_ONBOARDING",
                complianceGuard.isSimulationMode(),
                complianceGuard.isRealCommerceEnabled(),
                complianceGuard.getLegalLockMessage(),
                List.of(
                        "Phase 2 complete: Shop Owner JWT & Role-Based Access verified",
                        "Phase 3 queued: State, District & PIN code legal serviceability",
                        "Phase 4 queued: Shop registration, excise license upload & inventory stock management"
                )
        );
        return ApiResponse.ok("Shop owner portal overview fetched", overview);
    }

    public record ShopPortalOverview(
            Long ownerUserId,
            String ownerName,
            String mobile,
            String onboardingStage,
            boolean simulationMode,
            boolean realCommerceEnabled,
            String legalNotice,
            List<String> milestones
    ) {
    }
}
