package com.sipkart.auth.repository;

import com.sipkart.auth.entity.UserRoleEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRoleRepository extends JpaRepository<UserRoleEntity, Long> {
    boolean existsByUserIdAndRoleId(Long userId, Long roleId);
}
