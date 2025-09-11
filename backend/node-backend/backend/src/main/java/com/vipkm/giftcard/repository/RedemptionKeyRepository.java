package com.vipkm.giftcard.repository;

import com.vipkm.giftcard.entity.RedemptionKey;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RedemptionKeyRepository extends JpaRepository<RedemptionKey, Long> {
  Optional<RedemptionKey> findByKeyValue(String keyValue);
}