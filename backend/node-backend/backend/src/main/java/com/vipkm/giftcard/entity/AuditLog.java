package com.vipkm.giftcard.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * F – Audit log (forensic).
 */
@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Table(name = "audit_log")
public class AuditLog {

  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private Long userId;

  @Column(nullable = false)
  private String action;

  @Lob
  private String details;

  @Column(nullable = false)
  private LocalDateTime createdAt = LocalDateTime.now();
}