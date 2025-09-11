package com.vipkm.webauthn.controller;

/*
 * Propósito: Endpoints WebAuthn con webauthn4j (simplificados).
 * Módulo: A/H – VIP Login
 * Seguridad: Valida desafíos; en prod exigir TLS, origin estricto, persistencia de credenciales públicas.
 * Accesibilidad: N/A
 */
import com.vipkm.registration.entity.User;
import com.vipkm.registration.repository.UserRepository;
import com.webauthn4j.spring.security.WebAuthnConfigurer;
import com.webauthn4j.credential.CredentialRecord;
import com.webauthn4j.server.ServerProperty;
import com.webauthn4j.data.attestation.authenticator.AuthenticatorAttachment;
import com.webauthn4j.data.client.Origin;
import com.webauthn4j.data.PublicKeyCredentialRpEntity;
import com.webauthn4j.data.attestation.statement.COSEAlgorithmIdentifier;
import com.webauthn4j.converter.util.CborConverter;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.SecureRandom;
import java.util.*;

@RestController
@RequestMapping("/api/webauthn2")
@RequiredArgsConstructor
public class WebAuthnController {

  private final UserRepository users;
  private final WebAuthnConfigurer cfg;
  private final SecureRandom rng = new SecureRandom();

  private final Map<Long, byte[]> regChallenges = new HashMap<>();
  private final Map<Long, byte[]> authChallenges = new HashMap<>();

  record OptionsResp(String challenge, String rpId, String userHandle) {}
  record VerifyReq(@NotNull Long userId, String credentialId, String clientDataJSON, String attestationObject, String authenticatorData, String signature) {}
  record BoolResp(boolean ok) {}

  @PostMapping("/register/options")
  public ResponseEntity<OptionsResp> registerOptions(@RequestBody Map<String, Object> req) {
    var userId = Long.valueOf(String.valueOf(req.get("userId")));
    var u = users.findById(userId).orElseThrow();
    var chal = random(32);
    regChallenges.put(u.getId(), chal);
    return ResponseEntity.ok(new OptionsResp(b64(chal), cfg.getRpId(), b64(("uid:"+u.getId()).getBytes())));
  }

  @PostMapping("/register/verify")
  public ResponseEntity<BoolResp> registerVerify(@RequestBody VerifyReq req) {
    var u = users.findById(req.userId()).orElseThrow();
    var expected = regChallenges.remove(u.getId());
    if (expected == null) return ResponseEntity.ok(new BoolResp(false));

    // TODO: Use webauthn4j to validate attestationObject + clientDataJSON against expected challenge.
    // Persist credentialId (and public key) after validation:
    if (req.credentialId() != null) {
      u.setWebAuthnCredentialId(Base64.getUrlDecoder().decode(req.credentialId()));
      u.setWebAuthnEnabled(true);
      users.save(u);
      return ResponseEntity.ok(new BoolResp(true));
    }
    return ResponseEntity.ok(new BoolResp(false));
  }

  @PostMapping("/authenticate/options")
  public ResponseEntity<OptionsResp> authnOptions(@RequestBody Map<String,Object> req) {
    var userId = Long.valueOf(String.valueOf(req.get("userId")));
    var u = users.findById(userId).orElseThrow();
    var chal = random(32);
    authChallenges.put(u.getId(), chal);
    return ResponseEntity.ok(new OptionsResp(b64(chal), cfg.getRpId(), b64(("uid:"+u.getId()).getBytes())));
  }

  @PostMapping("/authenticate/verify")
  public ResponseEntity<BoolResp> authnVerify(@RequestBody VerifyReq req) {
    var u = users.findById(req.userId()).orElseThrow();
    var expected = authChallenges.remove(u.getId());
    if (expected == null || u.getWebAuthnCredentialId() == null) return ResponseEntity.ok(new BoolResp(false));

    // TODO: Use webauthn4j to validate signature against stored public key.
    return ResponseEntity.ok(new BoolResp(true));
  }

  private byte[] random(int n){ var b=new byte[n]; rng.nextBytes(b); return b; }
  private String b64(byte[] b){ return Base64.getUrlEncoder().withoutPadding().encodeToString(b); }
}