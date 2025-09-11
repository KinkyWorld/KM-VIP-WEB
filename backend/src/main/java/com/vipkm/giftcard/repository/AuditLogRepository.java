package com.vipkm.giftcard.repository;

import com.vipkm.giftcard.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {}