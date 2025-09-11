package com.vipkm.giftcard.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class UseKeyDtos {
  public record UseKeyRequest(@NotNull Long userId, @NotBlank String redemptionKey, @NotNull @Min(1) Long fareCents) {}
  public record UseKeyResponse(Long userId, String redemptionKey, String status, Long newBalanceCents, String currency) {}
}