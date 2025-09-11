package com.vipkm.webauthn.dto;

import jakarta.validation.constraints.NotNull;

/**
 * H/A – WebAuthn (VIP Login) – Stub DTOs for options & verification.
 * NOTE: Replace with webauthn4j integration for real attestation/assertion verification.
 */
public class WebAuthnDtos {

  public record RegisterOptionsRequest(@NotNull Long userId) {}
  public record RegisterOptionsResponse(String challengeBase64, String rpId, String userHandleBase64) {}

  public record RegisterVerifyRequest(
    @NotNull Long userId,
    String credentialIdBase64,
    String attestationObjectBase64,
    String clientDataJSONBase64
  ) {}
  public record RegisterVerifyResponse(boolean registered) {}

  public record AuthnOptionsRequest(@NotNull Long userId) {}
  public record AuthnOptionsResponse(String challengeBase64, String rpId) {}

  public record AuthnVerifyRequest(
    @NotNull Long userId,
    String credentialIdBase64,
    String authenticatorDataBase64,
    String clientDataJSONBase64,
    String signatureBase64
  ) {}
  public record AuthnVerifyResponse(boolean authenticated) {}
}