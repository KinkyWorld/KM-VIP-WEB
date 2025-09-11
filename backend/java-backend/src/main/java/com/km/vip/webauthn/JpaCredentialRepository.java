// Lenguaje: Java | Propósito: Implementar repositorio WebAuthn con JPA | Fecha: 11-09-2025
package com.km.vip.webauthn;

import com.km.vip.auth.*;
import com.yubico.webauthn.CredentialRepository;
import com.yubico.webauthn.RegistrationStorage;
import com.yubico.webauthn.data.*;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class JpaCredentialRepository implements CredentialRepository, RegistrationStorage {
  private final AppUserRepo users;
  private final WebauthnCredentialRepo creds;
  private final SecureRandom rnd = new SecureRandom();

  public JpaCredentialRepository(AppUserRepo users, WebauthnCredentialRepo creds) {
    this.users = users; this.creds = creds;
  }

  public AppUser getOrCreate(String username) {
    return users.findByUsername(username).orElseGet(() -> {
      AppUser u = new AppUser();
      u.setUsername(username);
      byte[] handle = new byte[32]; rnd.nextBytes(handle);
      u.setUserHandleB64(new ByteArray(handle).getBase64Url());
      return users.save(u);
    });
  }

  @Override
  public Set<PublicKeyCredentialDescriptor> getCredentialIdsForUsername(String username) {
    return creds.findByUserUsername(username).stream().map(c ->
        PublicKeyCredentialDescriptor.builder()
            .id(ByteArray.fromBase64Url(c.getCredentialIdB64()))
            .type(PublicKeyCredentialType.PUBLIC_KEY).build()
    ).collect(Collectors.toSet());
  }

  @Override
  public Optional<ByteArray> getUserHandleForUsername(String username) {
    return users.findByUsername(username).map(u -> ByteArray.fromBase64Url(u.getUserHandleB64()));
  }

  @Override
  public Optional<String> getUsernameForUserHandle(ByteArray userHandle) {
    String uh = userHandle.getBase64Url();
    return users.findAll().stream().filter(u -> u.getUserHandleB64().equals(uh)).map(AppUser::getUsername).findFirst();
  }

  @Override
  public Optional<RegisteredCredential> lookup(ByteArray credentialId, ByteArray userHandle) {
    var opt = creds.findByCredentialIdB64(credentialId.getBase64Url());
    if (opt.isEmpty()) return Optional.empty();
    var c = opt.get();
    var u = users.findByUsername(c.getUserUsername()).orElse(null);
    if (u == null) return Optional.empty();
    return Optional.of(RegisteredCredential.builder()
        .credentialId(credentialId)
        .userHandle(ByteArray.fromBase64Url(u.getUserHandleB64()))
        .publicKeyCose(ByteArray.fromBase64Url(c.getPublicKeyCoseB64()))
        .signatureCount(c.getCounter())
        .build());
  }

  @Override
  public Set<RegisteredCredential> lookupAll(ByteArray credentialId) {
    return creds.findByCredentialIdB64(credentialId.getBase64Url()).stream()
        .map(c -> RegisteredCredential.builder()
            .credentialId(credentialId)
            .userHandle(ByteArray.fromBase64Url(users.findByUsername(c.getUserUsername()).orElseThrow().getUserHandleB64()))
            .publicKeyCose(ByteArray.fromBase64Url(c.getPublicKeyCoseB64()))
            .signatureCount(c.getCounter()).build())
        .collect(Collectors.toSet());
  }

  public void saveNewCredential(String username, ByteArray credId, ByteArray pubKeyCose, long counter) {
    WebauthnCredentialEntity e = new WebauthnCredentialEntity();
    e.setUserUsername(username);
    e.setCredentialIdB64(credId.getBase64Url());
    e.setPublicKeyCoseB64(pubKeyCose.getBase64Url());
    e.setCounter(counter);
    creds.save(e);
  }

  public void updateCounter(String credIdB64, long newCounter) {
    creds.findByCredentialIdB64(credIdB64).ifPresent(c -> { c.setCounter(newCounter); creds.save(c); });
  }
}