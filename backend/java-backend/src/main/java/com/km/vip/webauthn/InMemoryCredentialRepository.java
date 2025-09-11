// Lenguaje: Java | Propósito: Almacenamiento WebAuthn en memoria para dev | Fecha: 11-09-2025
package com.km.vip.webauthn;

import com.yubico.webauthn.CredentialRepository;
import com.yubico.webauthn.RegistrationStorage;
import com.yubico.webauthn.data.*;
import java.security.SecureRandom;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class InMemoryCredentialRepository implements CredentialRepository, RegistrationStorage {
  public static class User {
    public final String username;
    public final ByteArray userHandle;
    public final List<Credential> credentials = new ArrayList<>();
    public String currentChallenge;
    public String currentAuthChallenge;
    public User(String username, ByteArray userHandle) { this.username = username; this.userHandle = userHandle; }
  }
  public static class Credential {
    public final ByteArray credentialId;
    public final ByteArray publicKeyCose;
    public long counter;
    public Credential(ByteArray credentialId, ByteArray publicKeyCose, long counter) {
      this.credentialId = credentialId; this.publicKeyCose = publicKeyCose; this.counter = counter;
    }
  }
  private final Map<String, User> byUsername = new ConcurrentHashMap<>();
  private final Map<ByteArray, String> usernameByHandle = new ConcurrentHashMap<>();
  private final SecureRandom random = new SecureRandom();

  public User getOrCreateUser(String username) {
    return byUsername.computeIfAbsent(username, u -> {
      byte[] handle = new byte[32]; random.nextBytes(handle);
      ByteArray h = new ByteArray(handle);
      usernameByHandle.put(h, username);
      return new User(username, h);
    });
  }

  @Override public Set<PublicKeyCredentialDescriptor> getCredentialIdsForUsername(String username) {
    var user = byUsername.get(username);
    if (user == null) return Set.of();
    return user.credentials.stream()
        .map(c -> PublicKeyCredentialDescriptor.builder().id(c.credentialId).type(PublicKeyCredentialType.PUBLIC_KEY).build())
        .collect(Collectors.toSet());
  }
  @Override public Optional<ByteArray> getUserHandleForUsername(String username) {
    var user = byUsername.get(username); return Optional.ofNullable(user == null ? null : user.userHandle);
  }
  @Override public Optional<String> getUsernameForUserHandle(ByteArray userHandle) {
    return Optional.ofNullable(usernameByHandle.get(userHandle));
  }
  @Override public Optional<RegisteredCredential> lookup(ByteArray credentialId, ByteArray userHandle) {
    var username = usernameByHandle.get(userHandle); if (username == null) return Optional.empty();
    var u = byUsername.get(username); if (u == null) return Optional.empty();
    return u.credentials.stream().filter(c -> c.credentialId.equals(credentialId))
        .findFirst().map(c -> RegisteredCredential.builder()
            .credentialId(c.credentialId).userHandle(u.userHandle).publicKeyCose(c.publicKeyCose).signatureCount(c.counter).build());
  }
  @Override public Set<RegisteredCredential> lookupAll(ByteArray credentialId) { return Set.of(); }
}