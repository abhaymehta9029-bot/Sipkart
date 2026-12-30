package com.sipkart.security;

import static org.assertj.core.api.Assertions.assertThat;

import com.sipkart.auth.entity.RoleEntity;
import com.sipkart.auth.entity.UserEntity;
import com.sipkart.auth.entity.UserRoleEntity;
import com.sipkart.common.enums.AccountStatus;
import com.sipkart.common.enums.RoleName;
import com.sipkart.config.JwtProperties;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

    @Test
    void generatesAndValidatesJwtWithUserId() {
        JwtProperties props = new JwtProperties(
                "sipkart-unit-test-secret-key-at-least-32-bytes-long",
                60_000L,
                "sipkart-test");
        JwtService jwtService = new JwtService(props);

        RoleEntity role = new RoleEntity();
        role.setRoleName(RoleName.ROLE_CUSTOMER);

        UserEntity user = new UserEntity();
        user.setFullName("Test Customer");
        user.setMobile("9876543210");
        user.setPasswordHash("hashed");
        user.setAccountStatus(AccountStatus.ACTIVE);

        UserRoleEntity userRole = new UserRoleEntity();
        userRole.setUser(user);
        userRole.setRole(role);
        user.getUserRoles().add(userRole);

        // Set user id via reflection for unit test
        try {
            var field = UserEntity.class.getDeclaredField("id");
            field.setAccessible(true);
            field.set(user, 42L);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }

        UserPrincipal principal = UserPrincipal.from(user);
        String token = jwtService.generateToken(principal);

        assertThat(jwtService.isTokenValid(token)).isTrue();
        assertThat(jwtService.extractUserId(token)).isEqualTo(42L);
        assertThat(jwtService.isTokenValid(token + "tampered")).isFalse();
    }
}
