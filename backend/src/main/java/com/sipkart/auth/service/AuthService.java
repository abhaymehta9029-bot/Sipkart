package com.sipkart.auth.service;

import com.sipkart.auth.dto.AuthDtos.AuthResponse;
import com.sipkart.auth.dto.AuthDtos.LoginRequest;
import com.sipkart.auth.dto.AuthDtos.OtpRequest;
import com.sipkart.auth.dto.AuthDtos.OtpRequestResponse;
import com.sipkart.auth.dto.AuthDtos.OtpVerifyRequest;
import com.sipkart.auth.dto.AuthDtos.OtpVerifyResult;
import com.sipkart.auth.dto.AuthDtos.RegisterRequest;
import com.sipkart.auth.dto.AuthDtos.UserSummary;
import com.sipkart.auth.entity.RoleEntity;
import com.sipkart.auth.entity.UserEntity;
import com.sipkart.auth.entity.UserRoleEntity;
import com.sipkart.auth.repository.RoleRepository;
import com.sipkart.auth.repository.UserRepository;
import com.sipkart.auth.repository.UserRoleRepository;
import com.sipkart.common.enums.AccountStatus;
import com.sipkart.common.enums.EligibilityStatus;
import com.sipkart.common.enums.OtpPurpose;
import com.sipkart.common.enums.PartnerAvailabilityStatus;
import com.sipkart.common.enums.PartnerVerificationStatus;
import com.sipkart.common.enums.RoleName;
import com.sipkart.common.enums.VerificationStatus;
import com.sipkart.common.exception.BadRequestException;
import com.sipkart.common.exception.ConflictException;
import com.sipkart.common.exception.ResourceNotFoundException;
import com.sipkart.common.exception.UnauthorizedException;
import com.sipkart.config.PlatformProperties;
import com.sipkart.customer.entity.CustomerProfileEntity;
import com.sipkart.customer.repository.CustomerProfileRepository;
import com.sipkart.delivery.entity.DeliveryPartnerEntity;
import com.sipkart.delivery.repository.DeliveryPartnerRepository;
import com.sipkart.security.JwtService;
import com.sipkart.security.UserPrincipal;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final CustomerProfileRepository customerProfileRepository;
    private final DeliveryPartnerRepository deliveryPartnerRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final OtpService otpService;
    private final AuditLogService auditLogService;
    private final PlatformProperties platformProperties;

    public AuthService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            UserRoleRepository userRoleRepository,
            CustomerProfileRepository customerProfileRepository,
            DeliveryPartnerRepository deliveryPartnerRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            OtpService otpService,
            AuditLogService auditLogService,
            PlatformProperties platformProperties) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
        this.customerProfileRepository = customerProfileRepository;
        this.deliveryPartnerRepository = deliveryPartnerRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.otpService = otpService;
        this.auditLogService = auditLogService;
        this.platformProperties = platformProperties;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request, String clientIp) {
        String mobile = request.mobile().trim();
        String email = request.email() != null && !request.email().isBlank()
                ? request.email().trim().toLowerCase()
                : null;

        if (userRepository.existsByMobile(mobile)) {
            throw new ConflictException("An account with this mobile number already exists");
        }
        if (email != null && userRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("An account with this email already exists");
        }

        RoleName targetRole = parseSelfRegisterRole(request.role());
        RoleEntity roleEntity = roleRepository.findByRoleName(targetRole)
                .orElseThrow(() -> new IllegalStateException("Seeded role missing: " + targetRole));

        UserEntity user = new UserEntity();
        user.setFullName(request.fullName().trim());
        user.setMobile(mobile);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setAccountStatus(AccountStatus.ACTIVE);
        user.setMobileVerified(false);
        user.setEmailVerified(false);
        user = userRepository.save(user);

        UserRoleEntity userRole = new UserRoleEntity();
        userRole.setUser(user);
        userRole.setRole(roleEntity);
        userRoleRepository.save(userRole);

        createRoleProfile(user, targetRole, request.dateOfBirth());

        auditLogService.record(
                user.getId(),
                "USER",
                user.getId().toString(),
                "USER_REGISTERED",
                "Registered user with role " + targetRole.name(),
                clientIp);

        UserEntity hydrated = userRepository.findByIdWithRoles(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Registered user not found"));
        return buildAuthResponse(hydrated);
    }

    @Transactional
    public AuthResponse login(LoginRequest request, String clientIp) {
        String identifier = request.identifier().trim();
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(identifier, request.password()));

        UserEntity user = userRepository.findByIdentifierWithRoles(identifier)
                .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));

        if (user.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new UnauthorizedException("Account is not active: " + user.getAccountStatus());
        }

        auditLogService.record(
                user.getId(),
                "USER",
                user.getId().toString(),
                "USER_LOGIN",
                "Authenticated via password",
                clientIp);

        return buildAuthResponse(user);
    }

    @Transactional
    public OtpRequestResponse requestOtp(OtpRequest request) {
        return otpService.generateOtp(request.mobile(), request.purpose());
    }

    @Transactional
    public OtpVerifyResult verifyOtp(OtpVerifyRequest request, String clientIp) {
        otpService.verifyOtp(request.mobile(), request.purpose(), request.otp());
        String mobile = request.mobile().trim();

        UserEntity user = userRepository.findByIdentifierWithRoles(mobile).orElse(null);
        if (user == null) {
            if (request.purpose() == OtpPurpose.LOGIN) {
                throw new ResourceNotFoundException("No user found for mobile: " + mobile);
            }
            return new OtpVerifyResult(
                    true,
                    "Mobile OTP verified; complete registration to create your SipKart account",
                    null);
        }

        if (user.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new UnauthorizedException("Account is not active: " + user.getAccountStatus());
        }

        user.setMobileVerified(true);
        userRepository.save(user);

        auditLogService.record(
                user.getId(),
                "USER",
                user.getId().toString(),
                "OTP_LOGIN_VERIFIED",
                "Verified OTP for purpose " + request.purpose(),
                clientIp);

        return new OtpVerifyResult(
                true,
                "Mobile OTP verified successfully",
                buildAuthResponse(user));
    }

    @Transactional(readOnly = true)
    public UserSummary getCurrentUser(Long userId) {
        UserEntity user = userRepository.findByIdWithRoles(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found"));
        return toUserSummary(user);
    }

    public UserSummary toUserSummary(UserEntity user) {
        List<String> roles = user.getUserRoles().stream()
                .map(ur -> ur.getRole().getRoleName().name())
                .sorted()
                .toList();
        return new UserSummary(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getMobile(),
                user.getAccountStatus(),
                user.isMobileVerified(),
                user.isEmailVerified(),
                roles,
                user.getCreatedAt()
        );
    }

    private AuthResponse buildAuthResponse(UserEntity user) {
        UserPrincipal principal = UserPrincipal.from(user);
        String token = jwtService.generateToken(principal);
        return new AuthResponse(
                token,
                "Bearer",
                jwtService.getExpirationSeconds(),
                platformProperties.simulationMode(),
                platformProperties.realCommerceEnabled(),
                toUserSummary(user)
        );
    }

    private void createRoleProfile(UserEntity user, RoleName role, LocalDate dateOfBirth) {
        if (role == RoleName.ROLE_CUSTOMER) {
            CustomerProfileEntity profile = new CustomerProfileEntity();
            profile.setUser(user);
            profile.setDateOfBirth(dateOfBirth);
            profile.setVerificationStatus(VerificationStatus.PENDING);
            if (dateOfBirth != null && platformProperties.simulationMode()) {
                int age = Period.between(dateOfBirth, LocalDate.now()).getYears();
                profile.setEligibilityStatus(
                        age >= 21 ? EligibilityStatus.ELIGIBLE_SIMULATED : EligibilityStatus.BLOCKED);
            } else {
                profile.setEligibilityStatus(EligibilityStatus.UNVERIFIED);
            }
            customerProfileRepository.save(profile);
        } else if (role == RoleName.ROLE_DELIVERY_PARTNER) {
            DeliveryPartnerEntity partner = new DeliveryPartnerEntity();
            partner.setUser(user);
            partner.setVerificationStatus(PartnerVerificationStatus.PENDING);
            partner.setAvailabilityStatus(PartnerAvailabilityStatus.OFFLINE);
            deliveryPartnerRepository.save(partner);
        }
    }

    private RoleName parseSelfRegisterRole(String rawRole) {
        String normalized = rawRole.trim().toUpperCase();
        if (!normalized.startsWith("ROLE_")) {
            normalized = "ROLE_" + normalized;
        }
        RoleName parsed;
        try {
            parsed = RoleName.valueOf(normalized);
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Unsupported role: " + rawRole);
        }
        if (parsed == RoleName.ROLE_ADMIN) {
            throw new BadRequestException("Admin accounts cannot be self-registered");
        }
        return parsed;
    }
}
