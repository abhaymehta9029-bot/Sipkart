package com.sipkart.customer.repository;

import com.sipkart.customer.entity.CustomerProfileEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CustomerProfileRepository extends JpaRepository<CustomerProfileEntity, Long> {

    @Query("SELECT cp FROM CustomerProfileEntity cp JOIN FETCH cp.user WHERE cp.user.id = :userId")
    Optional<CustomerProfileEntity> findByUserIdWithUser(@Param("userId") Long userId);

    Optional<CustomerProfileEntity> findByUserId(Long userId);
}
