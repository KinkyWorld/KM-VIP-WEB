package com.vipkm.giftcard.dto;

import jakarta.validation.constraints.*;

/**
 * B – Giftcard & Wallet DTOs
 */
public class GiftcardDtos {

  public record PurchaseRequest(
    @NotNull Long userId,
    @NotBlank String plan,             // Bronze | Silver | Gold | Luxe
    @Min(100) @NotNull Long amountCents
  ) {}

  public record PurchaseResponse(
    Long userId, Long newBalanceCents, String currency
  ) {}

  public record GenerateKeyRequest(
    @NotNull Long userId,
    @Min(1) @Max(10080) @NotNull Integer expiryMinutes,  // up to 7 days
    @Min(0) Long amountCapCents
  ) {}

  public record GenerateKeyResponse(
    String redemptionKey, String status, String expiresAt
  ) {}

  public record KeyStatusResponse(
    String redemptionKey, String status, String expiresAt, boolean walletCovers
  ) {}

  public record ValidateKeyRequest(
    @NotNull Long userId, @NotBlank String redemptionKey
  ) {}

  public record WalletBalanceResponse(
    Long userId, Long balanceCents, String currency
  ) {}
}