package com.sipkart.compliance;

import com.sipkart.common.exception.ComplianceBlockedException;
import com.sipkart.config.PlatformProperties;
import org.springframework.stereotype.Service;

@Service
public class ComplianceGuard {

    private static final String LEGAL_LOCK_MESSAGE =
            "Real-world alcohol sales, live payments, and live deliveries are disabled until state, "
                    + "district, shop, product, permit, and delivery permissions are legally verified.";

    private final PlatformProperties platformProperties;

    public ComplianceGuard(PlatformProperties platformProperties) {
        this.platformProperties = platformProperties;
    }

    public boolean isSimulationMode() {
        return platformProperties.simulationMode();
    }

    public boolean isRealCommerceEnabled() {
        return platformProperties.realCommerceEnabled();
    }

    public String getLegalLockMessage() {
        return LEGAL_LOCK_MESSAGE;
    }

    public void assertRealCommerceAllowed(String operation) {
        if (!platformProperties.realCommerceEnabled()) {
            throw new ComplianceBlockedException(
                    "Operation blocked (" + operation + "): " + LEGAL_LOCK_MESSAGE);
        }
    }

    public void assertSimulationOrRealCommerce(boolean simulatedRequest, String operation) {
        if (!simulatedRequest && !platformProperties.realCommerceEnabled()) {
            throw new ComplianceBlockedException(
                    "Non-simulated operation blocked (" + operation + "): " + LEGAL_LOCK_MESSAGE);
        }
    }
}
