package com.vipkm.webauthn;

/*
 * Propósito: Configuración WebAuthn4J (RP ID / origin).
 * Módulo: Auth / VIP Login
 * Seguridad: Base para validación real de FIDO2.
 * Accesibilidad: N/A (servidor)
 */
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.webauthn4j.spring.security.WebAuthnConfigurer;
import com.webauthn4j.spring.security.options.WebAuthnRegistrationRequestOptionsProvider;
import com.webauthn4j.spring.security.options.WebAuthnAuthenticationRequestOptionsProvider;

@Configuration
public class WebAuthnConfig {

  @Bean
  public WebAuthnConfigurer webAuthnConfigurer(
    @Value("${app.webauthn.rpId}") String rpId,
    @Value("${app.webauthn.origin}") String origin) {

    var cfg = new WebAuthnConfigurer();
    cfg.setRpId(rpId);
    cfg.setOrigins(java.util.Set.of(origin));
    return cfg;
  }

  @Bean
  public WebAuthnRegistrationRequestOptionsProvider registrationOptionsProvider() {
    return new WebAuthnRegistrationRequestOptionsProvider();
  }

  @Bean
  public WebAuthnAuthenticationRequestOptionsProvider authenticationOptionsProvider() {
    return new WebAuthnAuthenticationRequestOptionsProvider();
  }
}