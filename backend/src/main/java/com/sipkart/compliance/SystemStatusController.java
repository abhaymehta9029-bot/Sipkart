package com.sipkart.compliance;

import com.sipkart.common.response.ApiResponse;
import com.sipkart.config.PlatformProperties;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/system")
public class SystemStatusController {

    private final PlatformProperties platformProperties;
    private final ComplianceGuard complianceGuard;
    private final JdbcTemplate jdbcTemplate;

    public SystemStatusController(
            PlatformProperties platformProperties,
            ComplianceGuard complianceGuard,
            JdbcTemplate jdbcTemplate) {
        this.platformProperties = platformProperties;
        this.complianceGuard = complianceGuard;
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/status")
    public ApiResponse<SystemStatusResponse> getStatus() {
        boolean databaseConnected = false;
        Integer publicTableCount = 0;
        try {
            Integer ping = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            databaseConnected = (ping != null && ping == 1);
            publicTableCount = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM information_schema.tables "
                            + "WHERE table_schema = 'public' AND table_type = 'BASE TABLE'",
                    Integer.class);
        } catch (Exception ignored) {
            databaseConnected = false;
        }

        SystemStatusResponse payload = new SystemStatusResponse(
                "SipKart",
                platformProperties.currentPhase(),
                platformProperties.simulationMode(),
                platformProperties.realCommerceEnabled(),
                complianceGuard.getLegalLockMessage(),
                databaseConnected,
                publicTableCount != null ? publicTableCount : 0
        );
        return ApiResponse.ok("System status retrieved", payload);
    }

    public record SystemStatusResponse(
            String application,
            String currentPhase,
            boolean simulationMode,
            boolean realCommerceEnabled,
            String legalGateMessage,
            boolean databaseConnected,
            int databaseTableCount
    ) {
    }
}
