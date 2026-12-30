package com.sipkart.compliance;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sipkart.common.exception.ComplianceBlockedException;
import com.sipkart.config.PlatformProperties;
import org.junit.jupiter.api.Test;

class ComplianceGuardTest {

    @Test
    void realCommerceOperationsRemainBlockedUntilLegallyVerified() {
        PlatformProperties props = new PlatformProperties("Phase 1 & 2", true, false, 300);
        ComplianceGuard guard = new ComplianceGuard(props);

        assertThatThrownBy(() -> guard.assertRealCommerceAllowed("PAYMENT_CAPTURE"))
                .isInstanceOf(ComplianceBlockedException.class)
                .hasMessageContaining("legally verified");

        assertThatThrownBy(() -> guard.assertSimulationOrRealCommerce(false, "ORDER_DISPATCH"))
                .isInstanceOf(ComplianceBlockedException.class);

        assertThatCode(() -> guard.assertSimulationOrRealCommerce(true, "ORDER_DISPATCH"))
                .doesNotThrowAnyException();
    }
}
