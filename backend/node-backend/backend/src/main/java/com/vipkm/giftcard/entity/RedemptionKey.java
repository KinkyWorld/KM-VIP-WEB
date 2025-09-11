package com.vipkm.giftcard.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * B – Redemption Key lifecycle (PENDING→VALIDATED→USED/EXPIRED).
 */
@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Table(name = "redemption_key")
public class RedemptionKey {

  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false) private Long userId;

  @Column(nullable = false, unique = true, length = 64)
  private String keyValue;

  @Column(nullable = false)
  private String status; // PENDING | VALIDATED | USED | EXPIRED

  private Long amountCapCents;

  private LocalDateTime expiresAt;

  @Column(nullable = false)
  private LocalDateTime createdAt = LocalDateTime.now();
}