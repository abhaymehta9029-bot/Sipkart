package com.sipkart.admin.controller;

import com.sipkart.auth.dto.AuthDtos.UserSummary;
import com.sipkart.auth.entity.AuditLogEntity;
import com.sipkart.auth.entity.UserEntity;
import com.sipkart.auth.repository.AuditLogRepository;
import com.sipkart.auth.repository.UserRepository;
import com.sipkart.auth.service.AuditLogService;
import com.sipkart.auth.service.AuthService;
import com.sipkart.common.enums.AccountStatus;
import com.sipkart.common.enums.RoleName;
import com.sipkart.common.exception.BadRequestException;
import com.sipkart.common.exception.ResourceNotFoundException;
import com.sipkart.common.response.ApiResponse;
import com.sipkart.compliance.ComplianceGuard;
import com.sipkart.security.UserPrincipal;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserRepository userRepository;
    private final AuditLogRepository auditLogRepository;
    private final AuthService authService;
    private final AuditLogService auditLogService;
    private final ComplianceGuard complianceGuard;
    private final JdbcTemplate jdbcTemplate;

    public AdminController(
            UserRepository userRepository,
            AuditLogRepository auditLogRepository,
            AuthService authService,
            AuditLogService auditLogService,
            ComplianceGuard complianceGuard,
            JdbcTemplate jdbcTemplate) {
        this.userRepository = userRepository;
        this.auditLogRepository = auditLogRepository;
        this.authService = authService;
        this.auditLogService = auditLogService;
        this.complianceGuard = complianceGuard;
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/overview")
    @Transactional(readOnly = true)
    public ApiResponse<AdminOverviewResponse> getOverview() {
        List<UserEntity> users = userRepository.findAllWithRoles();
        long customers = countByRole(users, RoleName.ROLE_CUSTOMER);
        long shopOwners = countByRole(users, RoleName.ROLE_SHOP_OWNER);
        long partners = countByRole(users, RoleName.ROLE_DELIVERY_PARTNER);
        long admins = countByRole(users, RoleName.ROLE_ADMIN);

        Integer tableCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.tables "
                        + "WHERE table_schema = 'public' AND table_type = 'BASE TABLE'",
                Integer.class);

        List<AuditLogItem> recentAudit = auditLogRepository.findTop20ByOrderByCreatedAtDesc().stream()
                .map(a -> new AuditLogItem(
                        a.getId(),
                        a.getActorUserId(),
                        a.getEntityType(),
                        a.getEntityId(),
                        a.getAction(),
                        a.getDetails(),
                        a.getCreatedAt()))
                .toList();

        AdminOverviewResponse response = new AdminOverviewResponse(
                users.size(),
                customers,
                shopOwners,
                partners,
                admins,
                tableCount != null ? tableCount : 0,
                complianceGuard.isSimulationMode(),
                complianceGuard.isRealCommerceEnabled(),
                complianceGuard.getLegalLockMessage(),
                recentAudit
        );
        return ApiResponse.ok("Admin overview fetched", response);
    }

    @GetMapping("/users")
    @Transactional(readOnly = true)
    public ApiResponse<List<UserSummary>> listUsers() {
        List<UserSummary> users = userRepository.findAllWithRoles().stream()
                .map(authService::toUserSummary)
                .toList();
        return ApiResponse.ok("Users retrieved", users);
    }

    @PatchMapping("/users/{userId}/status")
    @Transactional
    public ApiResponse<UserSummary> updateUserStatus(
            @PathVariable Long userId,
            @Valid @RequestBody UpdateUserStatusRequest request,
            @AuthenticationPrincipal UserPrincipal principal,
            HttpServletRequest httpRequest) {
        if (userId.equals(principal.getUserId()) && request.accountStatus() != AccountStatus.ACTIVE) {
            throw new BadRequestException("Admins cannot deactivate their own active session account");
        }

        UserEntity target = userRepository.findByIdWithRoles(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        AccountStatus previous = target.getAccountStatus();
        target.setAccountStatus(request.accountStatus());
        userRepository.save(target);

        auditLogService.record(
                principal.getUserId(),
                "USER",
                target.getId().toString(),
                "USER_STATUS_UPDATED",
                "Changed accountStatus from " + previous + " to " + request.accountStatus(),
                httpRequest.getRemoteAddr());

        return ApiResponse.ok("User status updated", authService.toUserSummary(target));
    }

    private long countByRole(List<UserEntity> users, RoleName roleName) {
        return users.stream()
                .filter(u -> u.getUserRoles().stream()
                        .anyMatch(ur -> ur.getRole().getRoleName() == roleName))
                .count();
    }

    public record UpdateUserStatusRequest(@NotNull AccountStatus accountStatus) {
    }

    public record AuditLogItem(
            Long auditId,
            Long actorUserId,
            String entityType,
            String entityId,
            String action,
            String details,
            Instant createdAt
    ) {
    }

    public record AdminOverviewResponse(
            long totalUsers,
            long totalCustomers,
            long totalShopOwners,
            long totalPartners,
            long totalAdmins,
            int databaseTableCount,
            boolean simulationMode,
            boolean realCommerceEnabled,
            String legalLockMessage,
            List<AuditLogItem> recentAuditLogs
    ) {
    }
}
