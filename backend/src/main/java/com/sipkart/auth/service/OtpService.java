package com.sipkart.auth.service;

import com.sipkart.auth.dto.AuthDtos.OtpRequestResponse;
import com.sipkart.auth.entity.OtpVerificationEntity;
import com.sipkart.auth.repository.OtpVerificationRepository;
import com.sipkart.auth.repository.UserRepository;
import com.sipkart.common.enums.OtpPurpose;
import com.sipkart.common.exception.BadRequestException;
import com.sipkart.common.exception.ResourceNotFoundException;
import com.sipkart.config.PlatformProperties;
import java.security.SecureRandom;
import java.time.Instant;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OtpService {

    private static final int MAX_ATTEMPTS = 5;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final OtpVerificationRepository otpRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final PlatformProperties platformProperties;

    public OtpService(
            OtpVerificationRepository otpRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            PlatformProperties platformProperties) {
        this.otpRepository = otpRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.platformProperties = platformProperties;
    }

    @Transactional
    public OtpRequestResponse generateOtp(String mobile, OtpPurpose purpose) {
        String normalizedMobile = mobile.trim();
        if (purpose == OtpPurpose.LOGIN && !userRepository.existsByMobile(normalizedMobile)) {
            throw new ResourceNotFoundException("No registered account found for mobile: " + normalizedMobile);
        }

        String rawCode = String.format("%06d", SECURE_RANDOM.nextInt(1_000_000));
        Instant expiresAt = Instant.now().plusSeconds(platformProperties.otpExpirySeconds());

        OtpVerificationEntity entity = new OtpVerificationEntity();
        entity.setMobile(normalizedMobile);
        entity.setPurpose(purpose);
        entity.setOtpCodeHash(passwordEncoder.encode(rawCode));
        entity.setExpiresAt(expiresAt);
        entity.setVerified(false);
        entity.setAttempts(0);
        otpRepository.save(entity);

        boolean sim = platformProperties.simulationMode();
        String notice = sim
                ? "Simulation mode active: OTP is returned in response for local testing only."
                : "OTP dispatched to registered mobile number.";

        return new OtpRequestResponse(
                normalizedMobile,
                purpose,
                expiresAt,
                sim,
                sim ? rawCode : null,
                notice
        );
    }

    @Transactional
    public void verifyOtp(String mobile, OtpPurpose purpose, String code) {
        String normalizedMobile = mobile.trim();
        OtpVerificationEntity latest = otpRepository
                .findTopByMobileAndPurposeOrderByCreatedAtDesc(normalizedMobile, purpose)
                .orElseThrow(() -> new BadRequestException("No OTP request found for this mobile number"));

        if (latest.isVerified()) {
            throw new BadRequestException("This OTP has already been used");
        }
        if (latest.getExpiresAt().isBefore(Instant.now())) {
            throw new BadRequestException("OTP has expired; please request a new one");
        }
        if (latest.getAttempts() >= MAX_ATTEMPTS) {
            throw new BadRequestException("Maximum OTP verification attempts exceeded; request a new OTP");
        }

        latest.setAttempts(latest.getAttempts() + 1);
        if (!passwordEncoder.matches(code, latest.getOtpCodeHash())) {
            otpRepository.save(latest);
            throw new BadRequestException("Invalid OTP code");
        }

        latest.setVerified(true);
        otpRepository.save(latest);
    }
}
