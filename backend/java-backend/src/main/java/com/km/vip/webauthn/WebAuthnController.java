// Lenguaje: Java (Spring MVC + Yubico WebAuthn) | Propósito: Registro y login WebAuthn + sesión | Fecha: 11-09-2025
package com.km.vip.webauthn;

import com.km.vip.audit.AuditService;
import com.km.vip.security.SessionService;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.yubico.webauthn.AssertionRequest;
import com.yubico.webauthn.FinishAssertionOptions;
import com.yubico.webauthn.FinishRegistrationOptions;
import com.yubico.webauthn.RelyingParty;
import com.yubico.webauthn.StartAssertionOptions;
import com.yubico.webauthn.StartRegistrationOptions;
import com.yubico.webauthn.data.*;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.Optional;

@RestController
@RequestMapping("/api/webauthn")
@Validated
public class WebAuthnController {
  private final RelyingParty rp;
  private final JpaCredentialRepository repo;
  private final SessionService sessions;
  private final ChallengeService challenges;
  private final AuditService audit;

  public WebAuthnController(RelyingParty rp, JpaCredentialRepository repo, SessionService sessions, ChallengeService challenges, AuditService audit) {
    this.rp = rp; this.repo = repo; this.sessions = sessions; this.challenges = challenges; this.audit = audit;
  }

  public static class RegistrationOptionsRequest { public final String username; @JsonCreator public RegistrationOptionsRequest(@JsonProperty("username") String username){ this.username=username; } }

  @PostMapping("/registration/options")
  public ResponseEntity<?> registrationOptions(@RequestBody RegistrationOptionsRequest body) {
    if (body == null || body.username == null || body.username.isBlank()) return ResponseEntity.badRequest().body("{\"error\":\"username requerido\"}");
    var u = repo.getOrCreate(body.username);
    var userIdentity = UserIdentity.builder().name(u.getUsername()).displayName(u.getUsername()).id(ByteArray.fromBase64Url(u.getUserHandleB64())).build();
    var exclude = repo.getCredentialIdsForUsername(u.getUsername());
    var opts = rp.startRegistration(StartRegistrationOptions.builder()
        .user(userIdentity)
        .authenticatorSelection(AuthenticatorSelectionCriteria.builder().residentKey(ResidentKeyRequirement.PREFERRED).userVerification(UserVerificationRequirement.PREFERRED).build())
        .attestation(AttestationConveyancePreference.NONE)
        .excludeCredentials(exclude)
        .build());
    challenges.put(u.getUsername(), "reg", opts.getPublicKey().getChallenge().getBase64Url(), Duration.ofMinutes(10));
    return ResponseEntity.ok(opts);
  }

  public static class RegistrationVerifyRequest {
    public final String username;
    public final PublicKeyCredential<AuthenticatorAttestationResponse, ClientRegistrationExtensionOutputs> attResp;
    @JsonCreator public RegistrationVerifyRequest(@JsonProperty("username") String username, @JsonProperty("attResp") PublicKeyCredential<AuthenticatorAttestationResponse, ClientRegistrationExtensionOutputs> attResp) { this.username=username; this.attResp=attResp; }
  }

  @PostMapping("/registration/verify")
  public ResponseEntity<?> registrationVerify(@RequestBody RegistrationVerifyRequest body) {
    var u = repo.getOrCreate(body.username);
    var ch = challenges.get(u.getUsername(), "reg");
    if (ch == null) return ResponseEntity.badRequest().body("{\"error\":\"Sin challenge activo\"}");
    var request = PublicKeyCredentialCreationOptions.builder()
        .rp(rp.getIdentity())
        .user(UserIdentity.builder().name(u.getUsername()).displayName(u.getUsername()).id(ByteArray.fromBase64Url(u.getUserHandleB64())).build())
        .challenge(ByteArray.fromBase64Url(ch)).build();
    var result = rp.finishRegistration(FinishRegistrationOptions.builder().request(request).response(body.attResp).build());
    if (!result.isSuccess()) { audit.log("REG_FAIL", body.username, "finishRegistration=false"); return ResponseEntity.badRequest().body("{\"error\":\"Registro no verificado\"}"); }
    var info = result.getKeyId();
    var pubKey = result.getAttestation().getAuthenticatorData().getAttestedCredentialData().get().getCredentialPublicKey();
    repo.saveNewCredential(u.getUsername(), info.getId(), pubKey, 0);
    challenges.clear(u.getUsername(), "reg");
    audit.log("REG_OK", body.username, "cred="+info.getId().getBase64Url());
    return ResponseEntity.ok().body("{\"ok\":true}");
  }

  public static class AuthOptionsRequest { public final String username; @JsonCreator public AuthOptionsRequest(@JsonProperty("username") String username){ this.username=username; } }

  @PostMapping("/authentication/options")
  public ResponseEntity<?> authenticationOptions(@RequestBody AuthOptionsRequest body) {
    var allow = repo.getCredentialIdsForUsername(body.username);
    if (allow.isEmpty()) return ResponseEntity.badRequest().body("{\"error\":\"Usuario sin credenciales\"}");
    var req = rp.startAssertion(StartAssertionOptions.builder()
        .username(Optional.of(body.username))
        .userVerification(UserVerificationRequirement.PREFERRED)
        .allowCredentials(allow).build());
    challenges.put(body.username, "auth", req.getPublicKey().getChallenge().getBase64Url(), Duration.ofMinutes(10));
    return ResponseEntity.ok(req);
  }

  public static class AuthVerifyRequest {
    public final String username;
    public final PublicKeyCredential<AuthenticatorAssertionResponse, ClientAssertionExtensionOutputs> authResp;
    @JsonCreator public AuthVerifyRequest(@JsonProperty("username") String username, @JsonProperty("authResp") PublicKeyCredential<AuthenticatorAssertionResponse, ClientAssertionExtensionOutputs> authResp){ this.username=username; this.authResp=authResp; }
  }

  @PostMapping("/authentication/verify")
  public ResponseEntity<?> authenticationVerify(@RequestBody AuthVerifyRequest body) {
    var ch = challenges.get(body.username, "auth");
    if (ch == null) return ResponseEntity.badRequest().body("{\"error\":\"Sin challenge activo\"}");
    var request = AssertionRequest.builder()
        .publicKeyCredentialRequestOptions(PublicKeyCredentialRequestOptions.builder()
            .challenge(ByteArray.fromBase64Url(ch))
            .rpId(rp.getIdentity().getId())
            .allowCredentials(repo.getCredentialIdsForUsername(body.username))
            .userVerification(UserVerificationRequirement.PREFERRED).build())
        .username(Optional.of(body.username)).build();
    var result = rp.finishAssertion(FinishAssertionOptions.builder().request(request).response(body.authResp).build());
    if (!result.isSuccess()) { audit.log("LOGIN_FAIL", body.username, "finishAssertion=false"); return ResponseEntity.status(401).body("{\"error\":\"Autenticación fallida\"}"); }
    repo.updateCounter(result.getCredentialId().getBase64Url(), result.getSignatureCount());
    challenges.clear(body.username, "auth");
    var tokens = sessions.establishSession(body.username);
    audit.log("LOGIN_OK", body.username, "cred="+result.getCredentialId().getBase64Url());
    return ResponseEntity.ok().header("Set-Cookie", tokens.refreshCookie().toString())
        .body(java.util.Map.of("ok", true, "accessToken", tokens.accessToken()));
  }
}