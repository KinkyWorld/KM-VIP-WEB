// Lenguaje: Kotlin | Propósito: Configuración de seguridad WebAuthn | Fecha: 11-09-2025
package com.kmvip.config

import com.yubico.webauthn.RelyingParty
import com.yubico.webauthn.data.RelyingPartyIdentity
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.web.SecurityFilterChain
import org.springframework.web.cors.CorsConfiguration
import org.springframework.web.cors.CorsConfigurationSource
import org.springframework.web.cors.UrlBasedCorsConfigurationSource
import org.bouncycastle.crypto.params.Ed25519PrivateKeyParameters
import java.security.SecureRandom

@Configuration
@EnableWebSecurity
class SecurityConfig {

    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        return http
            .cors { it.configurationSource(corsConfigurationSource()) }
            .csrf { it.disable() }
            .authorizeHttpRequests { auth ->
                auth
                    .requestMatchers("/api/auth/**").permitAll()
                    .requestMatchers("/actuator/**").permitAll()
                    .anyRequest().authenticated()
            }
            .build()
    }

    @Bean
    fun corsConfigurationSource(): CorsConfigurationSource {
        val configuration = CorsConfiguration().apply {
            allowedOriginPatterns = listOf("http://localhost:*")
            allowedMethods = listOf("GET", "POST", "PUT", "DELETE", "OPTIONS")
            allowedHeaders = listOf("*")
            allowCredentials = true
        }
        
        return UrlBasedCorsConfigurationSource().apply {
            registerCorsConfiguration("/**", configuration)
        }
    }

    @Bean
    fun relyingParty(): RelyingParty {
        val rpIdentity = RelyingPartyIdentity.builder()
            .id("localhost")
            .name("KM VIP Platform")
            .build()

        return RelyingParty.builder()
            .identity(rpIdentity)
            .credentialRepository(InMemoryCredentialRepository())
            .origins(setOf("http://localhost:5173", "http://localhost:8081"))
            .build()
    }

    @Bean
    fun ed25519SigningKey(): Ed25519PrivateKeyParameters {
        val keyBytes = ByteArray(32)
        SecureRandom().nextBytes(keyBytes)
        return Ed25519PrivateKeyParameters(keyBytes, 0)
    }
}

class InMemoryCredentialRepository : com.yubico.webauthn.CredentialRepository {
    private val credentials = mutableMapOf<String, MutableSet<com.yubico.webauthn.RegisteredCredential>>()

    override fun getCredentialIdsForUsername(username: String): Set<com.yubico.webauthn.data.PublicKeyCredentialDescriptor> {
        return credentials[username]?.map { 
            com.yubico.webauthn.data.PublicKeyCredentialDescriptor.builder()
                .id(it.credentialId)
                .build()
        }?.toSet() ?: emptySet()
    }

    override fun getUserHandleForUsername(username: String): com.yubico.webauthn.data.ByteArray? {
        return com.yubico.webauthn.data.ByteArray(username.toByteArray())
    }

    override fun getUsernameForUserHandle(userHandle: com.yubico.webauthn.data.ByteArray): String? {
        return String(userHandle.bytes)
    }

    override fun lookup(credentialId: com.yubico.webauthn.data.ByteArray, userHandle: com.yubico.webauthn.data.ByteArray): com.yubico.webauthn.RegisteredCredential? {
        val username = getUsernameForUserHandle(userHandle) ?: return null
        return credentials[username]?.find { it.credentialId == credentialId }
    }

    override fun lookupAll(credentialId: com.yubico.webauthn.data.ByteArray): Set<com.yubico.webauthn.RegisteredCredential> {
        return credentials.values.flatten().filter { it.credentialId == credentialId }.toSet()
    }
}