package com.vipkm.webauthn.repository;

import com.vipkm.webauthn.entity.Credential;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CredentialRepository extends JpaRepository<Credential, Long> {
  Optional<Credential> findByCredentialId(byte[] credentialId);
  Optional<Credential> findFirstByUserId(Long userId);
}