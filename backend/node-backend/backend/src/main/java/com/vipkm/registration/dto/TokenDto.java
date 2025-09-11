package com.vipkm.registration.dto;

public record TokenDto(
  String authToken,
  Long userId
) {}