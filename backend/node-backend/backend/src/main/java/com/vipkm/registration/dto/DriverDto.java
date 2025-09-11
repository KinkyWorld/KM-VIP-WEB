package com.vipkm.registration.dto;

import jakarta.validation.constraints.*;

public record DriverDto(
  @NotNull Long userId,
  @NotBlank String nameOrNick,
  @Email @NotBlank String email,
  @Size(min = 8) @NotBlank String password,
  @NotBlank String licenseStatus,
  @NotNull Boolean hasFormalPhoto,
  @NotNull Boolean hasVehiclePhotos
) {}