package com.vipkm.giftcard.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * B – Wallet Ledger (append-only).
 * Seguridad: append-only; nunca actualizar/eliminar; reconciliación por sumatorio.
 */
@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Table(name = "wallet_ledger")
public class WalletLedgerEntry {

  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false) private Long userId;

  @Column(nullable = false) private String entryType; // CREDIT | DEBIT
  @Column(nullable = false) private Long amountCents;
  @Column(nullable = false) private String currency;

  private String description;

  @Column(nullable = false)
  private LocalDateTime createdAt = LocalDateTime.now();
}