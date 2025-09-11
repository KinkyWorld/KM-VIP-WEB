package com.vipkm.webauthn.controller;

import com.vipkm.webauthn.service.WebAuthnService;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Propósito: Endpoints WebAuthn con verificación real (webauthn4j)
 * Módulo: Auth / VIP Login
 * Seguridad: Desafío por usuario en memoria (demo). En prod: store (Redis) + TTL.
 * Accesibilidad: N/A
 */
@RestController
@RequestMapping("/api/webauthn3")
@RequiredArgsConstructor
public class WebAuthnV3Controller {

  private final WebAuthnService svc;
  private final Map<Long, byte[]> regChal = new ConcurrentHashMap<>();
  private final Map<Long, byte[]> authChal = new ConcurrentHashMap<>();

  record OptionsResp(String challenge, String rpId, String userHandle) {}
  record AuthnOptionsResp(String challenge, String rpId) {}
  record RegisterVerifyReq(@NotNull Long userId, String credentialId, String attestationObject, String clientDataJSON) {}
  record AuthnVerifyReq(@NotNull Long userId, String credentialId, String authenticatorData, String clientDataJSON, String signature) {}
  record BoolResp(boolean ok) {}

  @PostMapping("/register/options")
  public ResponseEntity<OptionsResp> regOptions(@RequestBody Map<String,Object> req) {
    var userId = Long.valueOf(String.valueOf(req.get("userId")));
    var o = svc.registrationOptions(userId);
    regChal.put(userId, o.challenge());
    return ResponseEntity.ok(new OptionsResp(b64(o.challenge()), o.rpId(), b64(o.userHandle())));
  }

  @PostMapping("/register/verify")
  public ResponseEntity<BoolResp> regVerify(@RequestBody RegisterVerifyReq req) {
    var ch = regChal.remove(req.userId());
    if (ch == null) return ResponseEntity.ok(new BoolResp(false));
    var ok = svc.registrationVerify(req.userId(), req.credentialId(), req.attestationObject(), req.clientDataJSON(), ch);
    return ResponseEntity.ok(new BoolResp(ok.ok()));
  }

  @PostMapping("/authenticate/options")
  public ResponseEntity<AuthnOptionsResp> authOptions(@RequestBody Map<String,Object> req) {
    var userId = Long.valueOf(String.valueOf(req.get("userId")));
    var o = svc.authenticationOptions(userId);
    authChal.put(userId, o.challenge());
    return ResponseEntity.ok(new AuthnOptionsResp(b64(o.challenge()), o.rpId()));
  }

  @PostMapping("/authenticate/verify")
  public ResponseEntity<BoolResp> authVerify(@RequestBody AuthnVerifyReq req) {
    var ch = authChal.remove(req.userId());
    if (ch == null) return ResponseEntity.ok(new BoolResp(false));
    var ok = svc.authenticationVerify(req.userId(), req.credentialId(), req.authenticatorData(), req.clientDataJSON(), req.signature(), ch);
    return ResponseEntity.ok(new BoolResp(ok.ok()));
  }

  private String b64(byte[] b){ return Base64.getUrlEncoder().withoutPadding().encodeToString(b); }
}