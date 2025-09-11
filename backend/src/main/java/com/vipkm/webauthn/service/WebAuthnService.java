package com.vipkm.webauthn.service;

import com.vipkm.registration.entity.User;
import com.vipkm.registration.repository.UserRepository;
import com.vipkm.webauthn.entity.Credential;
import com.vipkm.webauthn.repository.CredentialRepository;
import com.webauthn4j.WebAuthnManager;
import com.webauthn4j.authenticator.AuthenticatorImpl;
import com.webauthn4j.converter.util.CborConverter;
import com.webauthn4j.data.*;
import com.webauthn4j.data.attestation.authenticator.AttestedCredentialData;
import com.webauthn4j.data.client.*;
import com.webauthn4j.data.client.challenge.Challenge;
import com.webauthn4j.data.client.challenge.DefaultChallenge;
import com.webauthn4j.server.ServerProperty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.MalformedURLException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class WebAuthnService {

  private final UserRepository users;
  private final CredentialRepository creds;

  private final WebAuthnManager webAuthnManager = WebAuthnManager.createNonStrictWebAuthnManager();
  private final CborConverter cbor = new CborConverter();

  @Value("${app.webauthn.rpId}")    private String rpId;
  @Value("${app.webauthn.origin}")  private String origin;

  public record RegisterOptions(byte[] challenge, String rpId, byte[] userHandle) {}
  public record Bool(boolean ok) {}
  public record AuthnOptions(byte[] challenge, String rpId) {}

  public RegisterOptions registrationOptions(@NotNull Long userId) {
    var user = users.findById(userId).orElseThrow();
    var challenge = new DefaultChallenge();
    return new RegisterOptions(challenge.getValue(), rpId, ("uid:"+user.getId()).getBytes(StandardCharsets.UTF_8));
  }

  public Bool registrationVerify(Long userId, String credentialIdB64, String attestationObjectB64, String clientDataJSONB64, byte[] expectedChallenge) {
    var user = users.findById(userId).orElseThrow();
    try {
      var serverProperty = buildServerProperty(expectedChallenge);

      var attestationObject = Base64.getUrlDecoder().decode(attestationObjectB64);
      var clientDataJSON   = Base64.getUrlDecoder().decode(clientDataJSONB64);

      var regContext = new RegistrationRequest(attestationObject, clientDataJSON, serverProperty, false);
      var regData = webAuthnManager.parse(regContext);
      webAuthnManager.validate(regData);

      AttestedCredentialData acd = regData.getAttestationObject().getAuthenticatorData().getAttestedCredentialData();
      var pk = acd.getCredentialPublicKey();
      var credId = acd.getCredentialId();
      long signCount = regData.getAttestationObject().getAuthenticatorData().getSignCount();

      creds.save(Credential.builder()
        .userId(user.getId())
        .credentialId(credId)
        .publicKeyCose(pk)
        .signCount(signCount)
        .build());

      user.setWebAuthnEnabled(true);
      users.save(user);
      return new Bool(true);
    } catch (Exception e) {
      return new Bool(false);
    }
  }

  public AuthnOptions authenticationOptions(@NotNull Long userId) {
    var c = new DefaultChallenge();
    return new AuthnOptions(c.getValue(), rpId);
  }

  public Bool authenticationVerify(Long userId, String credentialIdB64, String authenticatorDataB64, String clientDataJSONB64, String signatureB64, byte[] expectedChallenge) {
    var user = users.findById(userId).orElseThrow();
    var credId = Base64.getUrlDecoder().decode(credentialIdB64);
    var cred = creds.findByCredentialId(credId).orElseThrow();

    try {
      var serverProperty = buildServerProperty(expectedChallenge);

      var clientDataJSON = Base64.getUrlDecoder().decode(clientDataJSONB64);
      var authenticatorData = Base64.getUrlDecoder().decode(authenticatorDataB64);
      var signature = Base64.getUrlDecoder().decode(signatureB64);

      var authenticator = new AuthenticatorImpl(cred.getCredentialId(), cred.getPublicKeyCose(), cred.getSignCount());
      var authnRequest = new AuthenticationRequest(
        credentialIdB64,
        null,
        authenticatorData,
        clientDataJSON,
        signature,
        null,
        serverProperty
      );

      var authnData = webAuthnManager.parse(authnRequest);
      webAuthnManager.validate(authnData, authenticator);

      // Update counter
      cred.setSignCount(authnData.getAuthenticatorData().getSignCount());
      creds.save(cred);

      return new Bool(true);
    } catch (Exception e) {
      return new Bool(false);
    }
  }

  private ServerProperty buildServerProperty(byte[] challenge) throws MalformedURLException {
    var originObj = new Origin(origin);
    Challenge ch = new DefaultChallenge(challenge);
    return new ServerProperty(originObj, rpId, ch, null);
  }
}