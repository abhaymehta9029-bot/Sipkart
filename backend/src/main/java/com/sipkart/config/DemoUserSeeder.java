package com.sipkart.config;

import com.sipkart.auth.entity.RoleEntity;
import com.sipkart.auth.entity.UserEntity;
import com.sipkart.auth.entity.UserRoleEntity;
import com.sipkart.auth.repository.RoleRepository;
import com.sipkart.auth.repository.UserRepository;
import com.sipkart.auth.repository.UserRoleRepository;
import com.sipkart.common.enums.AccountStatus;
import com.sipkart.common.enums.EligibilityStatus;
import com.sipkart.common.enums.PartnerAvailabilityStatus;
import com.sipkart.common.enums.PartnerVerificationStatus;
import com.sipkart.common.enums.RoleName;
import com.sipkart.common.enums.VerificationStatus;
import com.sipkart.customer.entity.CustomerProfileEntity;
import com.sipkart.customer.repository.CustomerProfileRepository;
import com.sipkart.delivery.entity.DeliveryPartnerEntity;
import com.sipkart.delivery.repository.DeliveryPartnerRepository;
import java.time.LocalDate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DemoUserSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoUserSeeder.class);

    private final PlatformProperties platformProperties;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final CustomerProfileRepository customerProfileRepository;
    private final DeliveryPartnerRepository deliveryPartnerRepository;
    private final PasswordEncoder passwordEncoder;

    public DemoUserSeeder(
            PlatformProperties platformProperties,
            UserRepository userRepository,
            RoleRepository roleRepository,
            UserRoleRepository userRoleRepository,
            CustomerProfileRepository customerProfileRepository,
            DeliveryPartnerRepository deliveryPartnerRepository,
            PasswordEncoder passwordEncoder) {
        this.platformProperties = platformProperties;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
        this.customerProfileRepository = customerProfileRepository;
        this.deliveryPartnerRepository = deliveryPartnerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!platformProperties.simulationMode()) {
            return;
        }

        seedUser("SipKart Compliance Admin", "admin@sipkart.local", "9000000001", RoleName.ROLE_ADMIN);
        seedUser("Aarav Customer (Sim)", "customer@sipkart.local", "9000000002", RoleName.ROLE_CUSTOMER);
        seedUser("Heritage Wines Owner (Sim)", "shop@sipkart.local", "9000000003", RoleName.ROLE_SHOP_OWNER);
        seedUser("Vikram Rider (Sim)", "partner@sipkart.local", "9000000004", RoleName.ROLE_DELIVERY_PARTNER);

        log.info("SipKart simulation mode demo users verified (password for demo accounts: SipKart@2026)");
    }

    private void seedUser(String fullName, String email, String mobile, RoleName roleName) {
        if (userRepository.existsByMobile(mobile)) {
            return;
        }

        RoleEntity role = roleRepository.findByRoleName(roleName)
                .orElseThrow(() -> new IllegalStateException("Missing seeded role: " + roleName));

        UserEntity user = new UserEntity();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setMobile(mobile);
        user.setPasswordHash(passwordEncoder.encode("SipKart@2026"));
        user.setAccountStatus(AccountStatus.ACTIVE);
        user.setMobileVerified(true);
        user.setEmailVerified(true);
        user = userRepository.save(user);

        UserRoleEntity userRole = new UserRoleEntity();
        userRole.setUser(user);
        userRole.setRole(role);
        userRoleRepository.save(userRole);

        if (roleName == RoleName.ROLE_CUSTOMER) {
            CustomerProfileEntity profile = new CustomerProfileEntity();
            profile.setUser(user);
            profile.setDateOfBirth(LocalDate.of(1996, 6, 15));
            profile.setVerificationStatus(VerificationStatus.PENDING);
            profile.setEligibilityStatus(EligibilityStatus.ELIGIBLE_SIMULATED);
            customerProfileRepository.save(profile);
        } else if (roleName == RoleName.ROLE_DELIVERY_PARTNER) {
            DeliveryPartnerEntity partner = new DeliveryPartnerEntity();
            partner.setUser(user);
            partner.setVehicleType("Two-Wheeler (Simulated)");
            partner.setVehicleNumber("MH01SIM2026");
            partner.setVerificationStatus(PartnerVerificationStatus.PENDING);
            partner.setAvailabilityStatus(PartnerAvailabilityStatus.OFFLINE);
            deliveryPartnerRepository.save(partner);
        }
    }
}
