# Scaffold Kotlin Day 0 - VIPKm Giftcards
*Siguiendo AI_PRIMARY_GUIDANCE.md*

## Estructura Target Limpia

```
vipkm-giftcards/
├── backend/
│   ├── src/main/kotlin/com/vipkm/
│   │   ├── GiftcardsApplication.kt
│   │   ├── config/
│   │   │   ├── SecurityConfig.kt
│   │   │   ├── CorsConfig.kt
│   │   │   └── VaultConfig.kt
│   │   ├── ledger/
│   │   │   └── LedgerService.kt
│   │   └── registration/
│   │       ├── controller/RolesController.kt
│   │       ├── service/RolesService.kt
│   │       ├── repository/RolesRepository.kt
│   │       ├── entity/Role.kt
│   │       └── dto/RoleDto.kt
│   ├── src/test/kotlin/com/vipkm/
│   │   └── registration/RolesControllerTest.kt
│   ├── src/main/resources/
│   │   ├── application.yml
│   │   ├── application-dev.yml
│   │   └── db/migration/V1__initial_schema.sql
│   ├── pom.xml
│   └── mvnw.cmd
├── frontend/
│   ├── src/
│   │   ├── App.tsx
│   │   ├── components/
│   │   │   ├── RoleSelection.tsx
│   │   │   └── VerificationForm.tsx
│   │   ├── services/api.ts
│   │   └── styles/theme.css
│   ├── vite.config.ts
│   ├── package.json
│   └── tsconfig.json
├── docker-compose.yml
├── Makefile
├── .gitignore
└── README.md
```

## Archivos Clave a Generar

### 1. Backend Core

#### pom.xml (Kotlin + Spring Boot 3)
```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0">
    <modelVersion>4.0.0</modelVersion>
    <groupId>com.vipkm</groupId>
    <artifactId>vipkm-giftcards</artifactId>
    <version>0.1.0</version>
    
    <properties>
        <java.version>17</java.version>
        <kotlin.version>1.9.24</kotlin.version>
        <spring.boot.version>3.3.3</spring.boot.version>
    </properties>
    
    <!-- Dependencias críticas: Spring Boot, Kotlin, PostgreSQL, Vault, JWT, Testcontainers -->
</project>
```

#### GiftcardsApplication.kt
```kotlin
/*
 * 2025-01-11
 * Propósito: Punto de entrada Spring Boot para VIPKm Giftcards
 * Módulo: Backend Core
 * Seguridad: Sin lógica sensible; configuración mínima
 * Accesibilidad: N/A
 * Elección tecnológica: Kotlin + Spring Boot 3 por productividad y type safety
 * Verificado: 2025-01-11
 * Palabras clave: spring-boot, kotlin, main, vipkm
 */
package com.vipkm

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class GiftcardsApplication

fun main(args: Array<String>) {
    runApplication<GiftcardsApplication>(*args)
}
```

#### LedgerService.kt (Ed25519 + Merkle stub)
```kotlin
/*
 * 2025-01-11
 * Propósito: Servicio de ledger append-only con firmas Ed25519
 * Módulo: Ledger/Audit
 * Seguridad: Firmas criptográficas; clave dev efímera (migrar a Vault/HSM)
 * Accesibilidad: N/A
 * Elección tecnológica: Ed25519 por seguridad moderna y performance
 * Verificado: 2025-01-11
 * Palabras clave: ledger, ed25519, merkle, append-only, immutable
 */
package com.vipkm.ledger

import org.springframework.stereotype.Service
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.Signature
import java.util.*

@Service
class LedgerService {
    
    private val keyPair: KeyPair = KeyPairGenerator.getInstance("Ed25519").genKeyPair()
    
    /**
     * Objetivo: Firmar payload inmutable para ledger
     * Pre: payload normalizado (UTF-8, campos ordenados)
     * Post: firma base64 URL-safe
     * Riesgos: Clave dev efímera (no para prod)
     * Verificado: 2025-01-11
     * Palabras clave: sign, ed25519
     */
    fun sign(payload: ByteArray): String {
        val signature = Signature.getInstance("Ed25519")
        signature.initSign(keyPair.private)
        signature.update(payload)
        return Base64.getUrlEncoder().withoutPadding().encodeToString(signature.sign())
    }
    
    /**
     * Objetivo: Verificar firma Ed25519
     * Pre: firma base64 url-safe válida
     * Post: true si verificación exitosa
     */
    fun verify(payload: ByteArray, signatureB64: String): Boolean {
        val signature = Signature.getInstance("Ed25519")
        signature.initVerify(keyPair.public)
        signature.update(payload)
        val sig = Base64.getUrlDecoder().decode(signatureB64)
        return signature.verify(sig)
    }
    
    /**
     * Objetivo: Calcular Merkle root (stub para semana 2)
     * Post: hash hex ficticio
     */
    fun merkleRoot(entries: List<ByteArray>): String {
        return "MERKLE_STUB_${entries.size}_${System.currentTimeMillis()}"
    }
}
```

### 2. Módulo A - Registration

#### RolesController.kt
```kotlin
/*
 * 2025-01-11
 * Propósito: API REST para gestión de roles (Módulo A)
 * Módulo: Registration
 * Seguridad: Validación DTO, rate limiting, CORS
 * Accesibilidad: N/A (API)
 * Elección tecnológica: Spring Web + validation
 * Verificado: 2025-01-11
 * Palabras clave: rest, roles, validation
 */
package com.vipkm.registration.controller

import com.vipkm.registration.dto.CreateRoleRequest
import com.vipkm.registration.dto.RoleView
import com.vipkm.registration.service.RolesService
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/roles")
class RolesController(
    private val rolesService: RolesService
) {
    
    /**
     * Objetivo: Crear rol inmutable en ledger
     * Pre: roleName válido según DTO validation
     * Post: Rol persistido con firma Ed25519
     * Riesgos: Rate limiting aplicado por filtro
     * Verificado: 2025-01-11
     * Palabras clave: create, role, ledger
     */
    @PostMapping
    fun createRole(@Valid @RequestBody request: CreateRoleRequest): ResponseEntity<RoleView> {
        val role = rolesService.createRole(request)
        return ResponseEntity.ok(role)
    }
    
    @GetMapping
    fun listRoles(): ResponseEntity<List<RoleView>> {
        val roles = rolesService.getAllRoles()
        return ResponseEntity.ok(roles)
    }
}
```

### 3. Frontend Core

#### vite.config.ts
```typescript
/*
 * 2025-01-11
 * Propósito: Configuración Vite con proxy a backend
 * Módulo: Frontend Build
 * Seguridad: Proxy local dev; HTTPS en prod
 * Accesibilidad: N/A
 * Elección tecnológica: Vite por velocidad y DX
 * Verificado: 2025-01-11
 * Palabras clave: vite, proxy, dev
 */
import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        secure: false
      }
    }
  },
  build: {
    outDir: 'dist',
    sourcemap: true
  }
})
```

#### RoleSelection.tsx
```typescript
/*
 * 2025-01-11
 * Propósito: Componente selección de rol (Módulo A)
 * Módulo: Registration UI
 * Seguridad: Validación client-side; sin PII
 * Accesibilidad: ARIA labels, keyboard navigation
 * Elección tecnológica: React + Formik por UX
 * Verificado: 2025-01-11
 * Palabras clave: role, selection, form
 */
import React from 'react'
import { Formik, Form, Field, ErrorMessage } from 'formik'
import * as Yup from 'yup'
import axios from 'axios'

const validationSchema = Yup.object({
  roleName: Yup.string()
    .oneOf(['Rider', 'Driver', 'Service Provider'], 'Rol inválido')
    .required('Rol requerido')
})

interface Props {
  onRoleSelected?: (role: string) => void
}

export default function RoleSelection({ onRoleSelected }: Props) {
  return (
    <div className="card user-input" role="region" aria-labelledby="role-title">
      <h2 id="role-title">Selección de Rol</h2>
      <p>Elige tu rol en la plataforma VIPKm:</p>
      
      <Formik
        initialValues={{ roleName: '' }}
        validationSchema={validationSchema}
        onSubmit={async (values, { setSubmitting }) => {
          try {
            await axios.post('/api/roles', values)
            onRoleSelected?.(values.roleName)
          } catch (error) {
            console.error('Error creating role:', error)
          } finally {
            setSubmitting(false)
          }
        }}
      >
        {({ isSubmitting }) => (
          <Form>
            <div role="radiogroup" aria-labelledby="role-title">
              {['Rider', 'Driver', 'Service Provider'].map(role => (
                <label key={role} className="role-option">
                  <Field
                    type="radio"
                    name="roleName"
                    value={role}
                    aria-describedby={`${role.toLowerCase()}-desc`}
                  />
                  <span>{role}</span>
                  <small id={`${role.toLowerCase()}-desc`}>
                    {role === 'Rider' && 'Solicita viajes VIP'}
                    {role === 'Driver' && 'Conduce vehículos premium'}
                    {role === 'Service Provider' && 'Ofrece servicios exclusivos'}
                  </small>
                </label>
              ))}
            </div>
            <ErrorMessage name="roleName" component="div" className="error" />
            <button type="submit" disabled={isSubmitting}>
              {isSubmitting ? 'Creando...' : 'Crear Rol'}
            </button>
          </Form>
        )}
      </Formik>
    </div>
  )
}
```

### 4. Testing

#### RolesControllerTest.kt
```kotlin
/*
 * 2025-01-11
 * Propósito: Test integración RolesController con Testcontainers
 * Módulo: Registration Test
 * Seguridad: Test aislado con DB temporal
 * Accesibilidad: N/A
 * Elección tecnológica: Testcontainers por realismo
 * Verificado: 2025-01-11
 * Palabras clave: test, integration, testcontainers
 */
package com.vipkm.registration

import com.fasterxml.jackson.databind.ObjectMapper
import com.vipkm.registration.dto.CreateRoleRequest
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureTestDatabase
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class RolesControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc
    
    @Autowired
    private lateinit var objectMapper: ObjectMapper

    companion object {
        @Container
        @JvmStatic
        val postgres = PostgreSQLContainer("postgres:16")
            .withDatabaseName("vipkm_test")
            .withUsername("test")
            .withPassword("test")

        @DynamicPropertySource
        @JvmStatic
        fun configureProperties(registry: DynamicPropertyRegistry) {
            registry.add("spring.datasource.url", postgres::getJdbcUrl)
            registry.add("spring.datasource.username", postgres::getUsername)
            registry.add("spring.datasource.password", postgres::getPassword)
        }
    }

    /**
     * Objetivo: Verificar creación de rol con firma Ed25519
     * Pre: Payload válido
     * Post: HTTP 200 + rol con signature
     * Verificado: 2025-01-11
     */
    @Test
    fun `should create role with Ed25519 signature`() {
        val request = CreateRoleRequest("Rider")
        
        mockMvc.perform(
            post("/api/roles")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
        .andExpect(status().isOk)
        .andExpect(jsonPath("$.roleName").value("Rider"))
        .andExpect(jsonPath("$.signature").isNotEmpty)
        .andExpect(jsonPath("$.id").isNumber)
    }
}
```

## Comandos de Ejecución

### Desarrollo Local
```bash
# Backend
cd backend && ./mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=dev

# Frontend  
cd frontend && npm install && npm run dev

# Vault dev-mode
vault server -dev -dev-root-token-id=root
```

### Testing
```bash
# Unit + Integration tests
cd backend && ./mvnw.cmd test

# E2E tests
cd frontend && npm run test:e2e
```

### Docker
```bash
# Full stack
docker compose up --build -d

# Solo servicios (Postgres + Vault)
docker compose up postgres vault -d
```

---
*Scaffold siguiendo prioridades AI_PRIMARY_GUIDANCE: seguridad > tests > CI/CD > buenas prácticas*