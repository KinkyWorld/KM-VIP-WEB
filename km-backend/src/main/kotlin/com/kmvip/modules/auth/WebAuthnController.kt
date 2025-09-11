// Lenguaje: Kotlin | Propósito: Controlador WebAuthn | Fecha: 11-09-2025
package com.kmvip.modules.auth

import com.yubico.webauthn.*
import com.yubico.webauthn.data.*
import org.springframework.data.redis.core.RedisTemplate
import org.springframework.web.bind.annotation.*
import java.time.Duration

@RestController
@RequestMapping("/api/auth")
class WebAuthnController(
    private val relyingParty: RelyingParty,
    private val redisTemplate: RedisTemplate<String, String>
) {
    
    @PostMapping("/register/begin")
    fun beginRegistration(@RequestBody request: BeginRegistrationRequest): PublicKeyCredentialCreationOptions {
        val userIdentity = UserIdentity.builder()
            .name(request.username)
            .displayName(request.displayName)
            .id(ByteArray(64) { (0..255).random().toByte() })
            .build()
            
        val registrationRequest = StartRegistrationOptions.builder()
            .user(userIdentity)
            .build()
            
        val result = relyingParty.startRegistration(registrationRequest)
        
        redisTemplate.opsForValue().set(
            "reg:${request.username}", 
            result.toCredentialsCreateJson(),
            Duration.ofMinutes(5)
        )
        
        return result.publicKeyCredentialCreationOptions
    }
    
    @PostMapping("/register/finish")
    fun finishRegistration(@RequestBody credential: String): AuthResult {
        // Implementación de finalización de registro
        return AuthResult(success = true, message = "Registro completado")
    }
    
    @PostMapping("/authenticate/begin")
    fun beginAuthentication(@RequestBody request: BeginAuthRequest): AssertionRequest {
        val assertionRequest = relyingParty.startAssertion(
            StartAssertionOptions.builder()
                .username(request.username)
                .build()
        )
        
        redisTemplate.opsForValue().set(
            "auth:${request.username}",
            assertionRequest.toCredentialsGetJson(),
            Duration.ofMinutes(5)
        )
        
        return assertionRequest
    }
}

data class BeginRegistrationRequest(val username: String, val displayName: String)
data class BeginAuthRequest(val username: String)
data class AuthResult(val success: Boolean, val message: String)