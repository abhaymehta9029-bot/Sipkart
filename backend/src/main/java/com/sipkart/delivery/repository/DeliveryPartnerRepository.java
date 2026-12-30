package com.sipkart.delivery.repository;

import com.sipkart.delivery.entity.DeliveryPartnerEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DeliveryPartnerRepository extends JpaRepository<DeliveryPartnerEntity, Long> {

    @Query("SELECT dp FROM DeliveryPartnerEntity dp JOIN FETCH dp.user WHERE dp.user.id = :userId")
    Optional<DeliveryPartnerEntity> findByUserIdWithUser(@Param("userId") Long userId);

    Optional<DeliveryPartnerEntity> findByUserId(Long userId);
}
