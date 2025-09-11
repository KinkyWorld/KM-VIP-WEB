package com.vipkm.registration.repository;

import com.vipkm.registration.entity.OtpCode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Optional;

public interface OtpRepository extends JpaRepository<OtpCode, Long> {
  Optional<OtpCode> findFirstByUserIdAndCodeAndExpiresAtAfter(Long userId, String code, LocalDateTime now);
}