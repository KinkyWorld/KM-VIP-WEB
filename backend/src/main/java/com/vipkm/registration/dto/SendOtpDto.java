package com.vipkm.registration.dto;

import jakarta.validation.constraints.NotNull;

public record SendOtpDto(
  @NotNull Long userId
) {}