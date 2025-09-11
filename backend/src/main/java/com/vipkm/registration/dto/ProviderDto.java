package com.vipkm.registration.dto;

import jakarta.validation.constraints.*;

public record ProviderDto(
  @NotNull Long userId,
  @NotBlank String companyName,
  @NotBlank String contactPerson,
  @Email @NotBlank String corporateEmail,
  @Pattern(regexp = "^[\\+\\d\\s\\-]{7,20}$") @NotBlank String phone,
  @NotBlank String serviceType
) {}