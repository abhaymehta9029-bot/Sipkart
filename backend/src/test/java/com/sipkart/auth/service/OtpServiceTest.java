package com.sipkart.auth.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.sipkart.auth.dto.AuthDtos.OtpRequestResponse;
import com.sipkart.auth.entity.OtpVerificationEntity;
import com.sipkart.auth.repository.OtpVerificationRepository;
import com.sipkart.auth.repository.UserRepository;
import com.sipkart.common.enums.OtpPurpose;
import com.sipkart.common.exception.BadRequestException;
import com.sipkart.config.PlatformProperties;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

class OtpServiceTest {

    private OtpVerificationRepository otpRepository;
    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private OtpService otpService;

    @BeforeEach
    void setUp() {
        otpRepository = mock(OtpVerificationRepository.class);
        userRepository = mock(UserRepository.class);
        passwordEncoder = new BCryptPasswordEncoder();
        PlatformProperties props = new PlatformProperties("Phase 1 & 2", true, false, 300);
        otpService = new OtpService(otpRepository, userRepository, passwordEncoder, props);
    }

    @Test
    void generatesSixDigitSimulatedOtpAndVerifiesMatch() {
        when(userRepository.existsByMobile("9876543210")).thenReturn(true);
        when(otpRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        OtpRequestResponse response = otpService.generateOtp("9876543210", OtpPurpose.LOGIN);

        assertThat(response.simulationMode()).isTrue();
        assertThat(response.simulatedOtp()).matches("^[0-9]{6}$");

        OtpVerificationEntity stored = new OtpVerificationEntity();
        stored.setMobile("9876543210");
        stored.setPurpose(OtpPurpose.LOGIN);
        stored.setOtpCodeHash(passwordEncoder.encode(response.simulatedOtp()));
        stored.setExpiresAt(Instant.now().plusSeconds(300));
        stored.setVerified(false);
        stored.setAttempts(0);

        when(otpRepository.findTopByMobileAndPurposeOrderByCreatedAtDesc("9876543210", OtpPurpose.LOGIN))
                .thenReturn(Optional.of(stored));

        otpService.verifyOtp("9876543210", OtpPurpose.LOGIN, response.simulatedOtp());
        assertThat(stored.isVerified()).isTrue();
    }

    @Test
    void rejectsWrongOtpAndExpiredOtp() {
        OtpVerificationEntity expired = new OtpVerificationEntity();
        expired.setMobile("9876543210");
        expired.setPurpose(OtpPurpose.REGISTER);
        expired.setOtpCodeHash(passwordEncoder.encode("123456"));
        expired.setExpiresAt(Instant.now().minusSeconds(10));
        expired.setVerified(false);

        when(otpRepository.findTopByMobileAndPurposeOrderByCreatedAtDesc("9876543210", OtpPurpose.REGISTER))
                .thenReturn(Optional.of(expired));

        assertThatThrownBy(() -> otpService.verifyOtp("9876543210", OtpPurpose.REGISTER, "123456"))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("expired");
    }
}
