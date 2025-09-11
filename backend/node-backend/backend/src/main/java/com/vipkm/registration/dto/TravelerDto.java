package com.vipkm.registration.dto;

import jakarta.validation.constraints.*;

public record TravelerDto(
  @NotNull Long userId,
  @NotBlank String nameOrNick,
  @Email @NotBlank String email,
  @Size(min = 8) @NotBlank String password,
  @Min(16) @Max(120) @NotNull Integer age,
  @Pattern(regexp = "\\d{4,8}") @NotBlank String travelPin,
  @Pattern(regexp = "^[A-Za-z\\-\\s]{3,24}$") @NotBlank String secretWord
) {}