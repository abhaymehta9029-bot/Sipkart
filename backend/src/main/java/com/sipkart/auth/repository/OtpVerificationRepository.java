package com.sipkart.auth.repository;

import com.sipkart.auth.entity.OtpVerificationEntity;
import com.sipkart.common.enums.OtpPurpose;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OtpVerificationRepository extends JpaRepository<OtpVerificationEntity, Long> {
    Optional<OtpVerificationEntity> findTopByMobileAndPurposeOrderByCreatedAtDesc(
            String mobile,
            OtpPurpose purpose
    );
}
