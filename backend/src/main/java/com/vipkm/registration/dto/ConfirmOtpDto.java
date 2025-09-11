package com.vipkm.registration.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record ConfirmOtpDto(
  @NotNull Long userId,
  @Pattern(regexp = "\\d{4,6}") String code
) {}