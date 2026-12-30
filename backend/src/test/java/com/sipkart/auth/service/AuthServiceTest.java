package com.sipkart.auth.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sipkart.auth.dto.AuthDtos.AuthResponse;
import com.sipkart.auth.dto.AuthDtos.RegisterRequest;
import com.sipkart.auth.entity.RoleEntity;
import com.sipkart.auth.entity.UserEntity;
import com.sipkart.auth.entity.UserRoleEntity;
import com.sipkart.auth.repository.RoleRepository;
import com.sipkart.auth.repository.UserRepository;
import com.sipkart.auth.repository.UserRoleRepository;
import com.sipkart.common.enums.AccountStatus;
import com.sipkart.common.enums.RoleName;
import com.sipkart.common.exception.BadRequestException;
import com.sipkart.common.exception.ConflictException;
import com.sipkart.config.JwtProperties;
import com.sipkart.config.PlatformProperties;
import com.sipkart.customer.repository.CustomerProfileRepository;
import com.sipkart.delivery.repository.DeliveryPartnerRepository;
import com.sipkart.security.JwtService;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

class AuthServiceTest {

    private UserRepository userRepository;
    private RoleRepository roleRepository;
    private UserRoleRepository userRoleRepository;
    private CustomerProfileRepository customerProfileRepository;
    private DeliveryPartnerRepository deliveryPartnerRepository;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        roleRepository = mock(RoleRepository.class);
        userRoleRepository = mock(UserRoleRepository.class);
        customerProfileRepository = mock(CustomerProfileRepository.class);
        deliveryPartnerRepository = mock(DeliveryPartnerRepository.class);
        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        AuthenticationManager authManager = mock(AuthenticationManager.class);
        JwtService jwtService = new JwtService(new JwtProperties(
                "sipkart-unit-test-secret-key-at-least-32-bytes-long", 60_000L, "sipkart"));
        OtpService otpService = mock(OtpService.class);
        AuditLogService auditLogService = mock(AuditLogService.class);
        PlatformProperties props = new PlatformProperties("Phase 1 & 2", true, false, 300);

        authService = new AuthService(
                userRepository,
                roleRepository,
                userRoleRepository,
                customerProfileRepository,
                deliveryPartnerRepository,
                passwordEncoder,
                authManager,
                jwtService,
                otpService,
                auditLogService,
                props
        );
    }

    @Test
    void blocksAdminSelfRegistration() {
        RegisterRequest req = new RegisterRequest(
                "Fake Admin", "9876543210", "admin@test.com", "StrongPass@1", "ADMIN", null);

        assertThatThrownBy(() -> authService.register(req, "127.0.0.1"))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Admin accounts cannot be self-registered");
    }

    @Test
    void rejectsDuplicateMobile() {
        when(userRepository.existsByMobile("9876543210")).thenReturn(true);
        RegisterRequest req = new RegisterRequest(
                "Riya", "9876543210", "riya@test.com", "StrongPass@1", "CUSTOMER", LocalDate.of(1998, 5, 1));

        assertThatThrownBy(() -> authService.register(req, "127.0.0.1"))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void registersCustomerCreatesProfileAndReturnsJwt() {
        RoleEntity customerRole = new RoleEntity();
        customerRole.setRoleName(RoleName.ROLE_CUSTOMER);

        when(userRepository.existsByMobile("9876543210")).thenReturn(false);
        when(userRepository.existsByEmailIgnoreCase("riya@test.com")).thenReturn(false);
        when(roleRepository.findByRoleName(RoleName.ROLE_CUSTOMER)).thenReturn(Optional.of(customerRole));

        when(userRepository.save(any(UserEntity.class))).thenAnswer(inv -> {
            UserEntity u = inv.getArgument(0);
            try {
                var idField = UserEntity.class.getDeclaredField("id");
                idField.setAccessible(true);
                idField.set(u, 101L);
            } catch (ReflectiveOperationException ignored) {
            }
            return u;
        });

        when(userRepository.findByIdWithRoles(101L)).thenAnswer(inv -> {
            UserEntity u = new UserEntity();
            try {
                var idField = UserEntity.class.getDeclaredField("id");
                idField.setAccessible(true);
                idField.set(u, 101L);
            } catch (ReflectiveOperationException ignored) {
            }
            u.setFullName("Riya");
            u.setEmail("riya@test.com");
            u.setMobile("9876543210");
            u.setPasswordHash("encoded");
            u.setAccountStatus(AccountStatus.ACTIVE);
            UserRoleEntity ur = new UserRoleEntity();
            ur.setUser(u);
            ur.setRole(customerRole);
            u.getUserRoles().add(ur);
            return Optional.of(u);
        });

        RegisterRequest req = new RegisterRequest(
                "Riya", "9876543210", "riya@test.com", "StrongPass@1", "CUSTOMER", LocalDate.of(1998, 5, 1));
        AuthResponse response = authService.register(req, "127.0.0.1");

        assertThat(response.accessToken()).isNotBlank();
        assertThat(response.simulationMode()).isTrue();
        assertThat(response.realCommerceEnabled()).isFalse();
        assertThat(response.user().roles()).containsExactly("ROLE_CUSTOMER");
        verify(customerProfileRepository).save(any());
    }
}
