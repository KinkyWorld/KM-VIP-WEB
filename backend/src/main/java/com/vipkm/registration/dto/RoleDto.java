package com.vipkm.registration.dto;

import jakarta.validation.constraints.NotBlank;

public record RoleDto(
  @NotBlank String role
) {}