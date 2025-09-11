// Lenguaje: Java | Propósito: Beans de WebAuthn (RP y repo de credenciales) | Fecha: 11-09-2025
package com.km.vip.webauthn;

import com.yubico.webauthn.RelyingParty;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.Optional;
import java.util.Set;

@Configuration
public class WebAuthnConfig {

  @Bean @Primary
  public JpaCredentialRepository credentialRepository(JpaCredentialRepository jpaRepo) {
    return jpaRepo;
  }

  @Bean
  public RelyingParty relyingParty(
      @Value("${app.rpId:localhost}") String rpId,
      @Value("${app.origin:http://localhost:5173}") String origin,
      @Value("${app.rpName:KM VIP WEB (Java)}") String rpName,
      JpaCredentialRepository repo
  ) {
    return RelyingParty.builder()
        .identity(com.yubico.webauthn.data.RelyingPartyIdentity.builder().id(rpId).name(rpName).build())
        .credentialRepository(repo)
        .origins(Set.of(origin))
        .build();
  }
}