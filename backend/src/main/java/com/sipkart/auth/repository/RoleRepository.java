package com.sipkart.auth.repository;

import com.sipkart.auth.entity.RoleEntity;
import com.sipkart.common.enums.RoleName;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<RoleEntity, Long> {
    Optional<RoleEntity> findByRoleName(RoleName roleName);
}
