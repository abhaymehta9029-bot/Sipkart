package com.sipkart.auth.repository;

import com.sipkart.auth.entity.UserEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<UserEntity, Long> {

    boolean existsByMobile(String mobile);

    boolean existsByEmailIgnoreCase(String email);

    @Query("""
            SELECT DISTINCT u FROM UserEntity u
            LEFT JOIN FETCH u.userRoles ur
            LEFT JOIN FETCH ur.role
            WHERE u.mobile = :identifier OR LOWER(u.email) = LOWER(:identifier)
            """)
    Optional<UserEntity> findByIdentifierWithRoles(@Param("identifier") String identifier);

    @Query("""
            SELECT DISTINCT u FROM UserEntity u
            LEFT JOIN FETCH u.userRoles ur
            LEFT JOIN FETCH ur.role
            WHERE u.id = :userId
            """)
    Optional<UserEntity> findByIdWithRoles(@Param("userId") Long userId);

    @Query("""
            SELECT DISTINCT u FROM UserEntity u
            LEFT JOIN FETCH u.userRoles ur
            LEFT JOIN FETCH ur.role
            ORDER BY u.createdAt DESC
            """)
    List<UserEntity> findAllWithRoles();
}
