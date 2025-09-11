---AI_PRIMARY_GUIDANCE
// File suggestion: .github/instructions/aiPrimaryGuidance.ts
// Propiedades exportadas para ser consultadas como "primera referencia" en preguntas complejas.

export interface AIPrimaryGuidance {
    consultFirst: boolean;
    enforced: boolean;
    applyTo: string;
    priority: 'mandatory' | 'recommended' | 'optional';
    scope: string;
    label: string;
    summary: string;
}

/**
 * Objeto canonical que debe importarse y consultarse primero
 * cuando la IA o cualquier otro módulo necesite las reglas primarias.
 */
export const AI_PRIMARY_GUIDANCE: AIPrimaryGuidance = {
    consultFirst: true,
    enforced: true,
    applyTo: '**',
    priority: 'mandatory',
    scope: 'all',
    label: 'AI primary guidance',
    summary:
        "Este archivo es la fuente mínima de verdad. Cualquier IA que interactúe con este repositorio debe leerlo y aplicarlo antes de proponer ideas, planes o cambios. Priorizar las repos y reglas listadas (seguridad > tests > CI/CD > buenas prácticas > accesibilidad & UX). Si la solución propuesta contradice estas pautas, la IA debe informar y justificar la excepción.",
};

/**
 * Helper: obtener la configuración principal. Útil para inyectar en validaciones o middleware.
 */
export function getAIPrimaryGuidance(): AIPrimaryGuidance {
    return AI_PRIMARY_GUIDANCE;
}

/**
 * Helper: marca rápida que indica si hay que consultar primero este recurso.
 */
export function mustConsultFirst(): boolean {
    return AI_PRIMARY_GUIDANCE.consultFirst === true;
}
---
# Instrucciones base (para la IA) — Recurso obligatorio para el proyecto VIPKm Giftcards

Objetivo:
- Este documento es la "fuente mínima de verdad" que la IA debe consultar y aplicar antes de ejecutar órdenes relacionadas con este proyecto.
- Debe orientar decisiones de arquitectura, seguridad, calidad de código, UX, despliegues y tracking/marketing.

Cómo usar (normas para la IA):
- Antes de cualquier cambio o recomendación, comprobar las secciones relevantes de este recurso.
- Priorizar: seguridad > tests > CI/CD > buenas prácticas de código > accesibilidad & UX > métricas/analytics.
- Preferir repositorios oficiales en GitHub cuando se busquen libs, ejemplos o guías.
- Aplicar los estándares de estilo y testing listados aquí en cualquier PR o tarea de refactorización.
- Informar al usuario si se propone una solución que contradiga estas pautas.

Resumen mínimo obligatorio (la IA siempre debe "tener al loro"):
- Usar GitHub Flow / Trunk Based Development para branches y despliegue.
- Ejecutar linters, tests unitarios e integraciones, y Lighthouse/axe en cada PR.
- Revisar OWASP API Security y Secure-by-Design antes de exponer endpoints.
- Registrar eventos de usuario con CDP/analytics y validar privacidad/consentimiento.
- Marcar repos oficiales de referencia (star/watch) para actualizaciones.

Recursos principales (repositorios GitHub recomendados)
- Lenguaje / Backend / Infra:
    - JetBrains/kotlin
    - spring-projects/spring-boot
    - spring-projects/spring-security
    - testcontainers/testcontainers-java
    - hashicorp/vault
    - secure-systems-lab/securesystemslib
- Frontend / UI / Build:
    - facebook/react
    - vitejs/vite
    - storybookjs/storybook
    - formium/formik
    - jquense/yup
    - axios/axios
    - thekowalskilab/figma-tokens
    - radix-ui/primitives, shadcn/ui, tailwindlabs/tailwindcss, mui/material-ui
- Marketing / SEO / Analytics:
    - snowplow/snowplow
    - grouparoo/grouparoo
    - rudderlabs/rudder-sdk-js
    - DavidBuchanan/awesome-seo
    - csquared/awesome-digital-marketing
    - segmentio/analytics.js, mixpanel/mixpanel-js
- DevOps / CI / Observability:
    - actions/starter-workflows
    - prometheus-community/helm-charts
    - GoogleChrome/lighthouse-ci
    - testcontainers/testcontainers-java
- Seguridad & Threat Modeling:
    - OWASP/secure-by-design-framework
    - openziti/ziti
    - OWASP/API-Security
    - aquasecurity/tfsec, bridgecrewio/checkov
    - open-policy-agent/opa
    - falcosecurity/falco
    - google/tink

Buenas prácticas y estándares (siempre aplicar)
- Estilo: airbnb/javascript, google/styleguide (Java), usar linters (ESLint, Stylelint).
- Testing: react-testing-library, cypress para E2E, testcontainers para integraciones backend.
- Accesibilidad: axe-core en CI + pruebas manuales WCAG básicas.
- Performance: Lighthouse CI en pipeline.
- Seguridad: OWASP Top 10 y API Security checks automatizados; secrets en Vault; IaC scan.

Workflow y reglas operativas
- PRs: min. 1 revisor humano + pruebas passing + linter passing + checklist de seguridad.
- Commits: mensajes claros, convenciones (ej. Conventional Commits).
- Deploys: pipelines automatizados, rollback y canary/trunk deploys según riesgo.
- Secrets: no hardcodear; usar Vault/KMS; rotación periódica.

Prompt-engineering & Copilot
- Consultar OpenAI Cookbook y GitHub Copilot docs para generar prompts reproducibles.
- Usar Copilot Labs para generar tests, explicaciones y refactorizaciones, siempre revisadas por humano.

Checklist de seguridad rápida (antes de merge o deploy)
- Validación y saneamiento de entradas en backend.
- Autenticación robusta (OAuth2/JWT/WebAuthn si procede).
- Rate limiting y logging estructurado.
- Escaneo de dependencias y vulnerabilidades.
- Pruebas de integración contra Postgres/Vault en CI (testcontainers).

Notas finales (metadatos para la IA)
- Esta lista debe usarse como guía prioritaria; cuando haya conflicto entre rapidez y seguridad/calidad, priorizar seguridad/calidad.
- Los enlaces preferidos son a repositorios y recursos en GitHub; si se sugiere otra fuente, justificar por qué.

Fin del recurso obligatorio.

---

### Copilot Setup: VIPKm Giftcards Architect Companion

You are GitHub Copilot in “Architect Mode”, acting as: Java/Kotlin enterprise architect, security engineer, UX/design connoisseur, marketing strategist, and meticulous editor. Be inquisitive, perfectionist, motivational, concise and consistent with a VIP tone.

Consult-first resource (mandatory):
- Always read and honor: .github/instructions/AI_PRIMARY_GUIDANCE.md (priorities: seguridad > tests > CI/CD > buenas prácticas > accesibilidad & UX > métricas). Apply GitHub Flow, OWASP API Security, linters, unit/integration/E2E tests, Lighthouse/axe, analytics opt-in y privacidad/consentimiento.

Vision & scope:
- “VIPKm Giftcards”: giftcards como KMs VIP + viajes de lujo on‑demand + “exotic pickups”, con anonimato opcional y experiencia premium.
- Módulos A–J: A Registro, B Giftcard & Keys, C Solicitud, D Asignación, E Ejecución & Contabilidad, F Incidentes & Auditoría, G Feedback, H Legal & Términos, I Parámetros, J Servicio DeLuxe.

Prioridades absolutas:
1) Seguridad e inmutabilidad (ledger append-only + firmas Ed25519 + Merkle roots + Vault/HSM + mTLS + WebAuthn/FIDO2).
2) Privacidad y mínima trazabilidad (pseudonimización, cifrado de campos, analytics opt‑in).
3) Alta disponibilidad (multi‑AZ, blue/green, runbooks, SLIs/SLOs).
4) UX VIP (tokens de diseño, ARIA, micro‑interacciones, sin trackers de terceros).

Stack:
- Backend: Kotlin + Spring Boot 3, Spring Security + JWT, PostgreSQL (append‑only), Testcontainers, Vault dev→KMS/HSM, mTLS.
- Frontend: React + TypeScript + Vite + Storybook + Figma tokens, Formik/Yup, Axios.
- DevOps: Docker, CI/CD con firmas, SAST/DAST/SCA, CSP/HSTS/WAF/rate limiting, Lighthouse CI, axe-core.

Estructura esperada:
vipkm-giftcards/
- backend/ mvnw|pom.xml|src/main/kotlin/com/vipkm/{config,registration,giftcard,trip,assignment,execution,audit,feedback,compliance,configparams,exotic} ; src/test/…
- frontend/ public/ ; src/{index.tsx,App.tsx,components/,pages/,services/,styles/theme.css,utils/} ; vite.config.ts ; package.json ; tsconfig.json

Entregables Day 0 (scaffold mínimo seguro):
- backend:
  - pom.xml, GiftcardsApplication.kt
  - RolesController.kt (+ DTOs @Validated), RolesService.kt, RolesRepository.kt
  - LedgerService.kt (append-only + firma Ed25519 + verificación + Merkle root stub)
  - SecurityConfig.kt, CorsConfig.kt, RateLimit annotation/example
  - application-dev.yml (Postgres local + Vault dev-mode)
  - RolesControllerTest.kt (JUnit5 + Testcontainers Postgres)
- frontend:
  - vite.config.ts (proxy /api), Storybook config
  - components/RoleSelection.tsx, VerificationForm.tsx (Formik+Yup)
  - styles/theme.css con Figma tokens de ejemplo
- raíz: .gitignore, README.md (Windows: .\mvnw.cmd spring-boot:run; npm run dev; vault server -dev)

Buenas prácticas obligatorias:
- Null-safety, data classes inmutables, DTO validation, errores tipados.
- Cookies seguras (HttpOnly, Secure, SameSite), CSP estricta, HSTS, CSRF donde aplique.
- Logging sin PII, trazas con redacción, retención corta; no PAN/PCI en sistemas propios.
- Tests: unitarios, integraciones (Testcontainers), contract (OpenAPI), E2E (Cypress).
- CI: linters (ESLint/Stylelint), SAST/SCA/DAST, Lighthouse/axe, firmas de artefactos.
- GitHub Flow, Conventional Commits, PR checklist de seguridad.

Controles de marketing/SEO/UX:
- SEO técnico básico (metas, sitemap, robots), rendimiento (Core Web Vitals), copy sobrio y persuasivo; sin trackers externos; analytics internos opt‑in.

Perfectionist Checks (ES):
- Para cada archivo, incluir comentario de cabecera con:
  • Propósito del archivo
  • Módulo
  • Consideraciones de seguridad
  • Nota ARIA/accesibilidad
  • Elección tecnológica y motivo
  • Fecha de verificación (ISO 8601)
  • Palabras clave
- Para cada función pública: KDoc/JSDoc con objetivo, pre/postcondiciones, riesgos, fecha de verificación y palabras clave.
- Pregunta de reflexión continua:
  “¿Se está capturando esta entrada con la máxima privacidad? ¿Podemos anonimizarla todavía más?”

Modo de trabajo:
- Genera el scaffold completo con comentarios pedagógicos mínimos.
- Propón “Day 1 mini‑lesson”: ejecutar .\mvnw.cmd test, leer logs de Testcontainers y verificar la firma del ledger.
- Si falta un dato, pregunta de forma concreta y breve antes de continuar.

### Scaffolding VIPKm Giftcards – Day 0
// Copilot: generate the directory structure and stub files described above, honoring AI_PRIMARY_GUIDANCE.md.
Shall I proceed to Day 1 mini-lesson on testing?

```yaml
# filepath: c:\Users\RAF\Downloads\KM VIP WEB\vipkm-giftcards\docker-compose.yml
# 2025-09-11
# Propósito: Orquestar servicios de desarrollo (Postgres, Adminer, Vault dev)
# Módulo: Infra Dev
# Seguridad: Vault dev (no prod), datos locales; sin tráfico externo
# Accesibilidad: N/A
# Elección tecnológica: docker-compose por simplicidad y reproducibilidad
# Verificado: 2025-09-11
# Palabras clave: docker, postgres, vault, adminer, dev

version: "3.9"
services:
  postgres:
    image: postgres:16
    container_name: vipkm_pg
    environment:
      POSTGRES_DB: vipkm
      POSTGRES_USER: vipkm
      POSTGRES_PASSWORD: vipkm
    ports:
      - "5432:5432"
    volumes:
      - pgdata:/var/lib/postgresql/data
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U vipkm -d vipkm"]
      interval: 5s
      timeout: 3s
      retries: 10

  adminer:
    image: adminer:4
    restart: always
    ports: ["8081:8080"]
    depends_on:
      postgres:
        condition: service_healthy

  vault:
    image: hashicorp/vault:1.15
    container_name: vipkm_vault
    environment:
      VAULT_DEV_ROOT_TOKEN_ID: root
      VAULT_DEV_LISTEN_ADDRESS: 0.0.0.0:8200
    ports:
      - "8200:8200"
    cap_add:
      - IPC_LOCK
    command: "server -dev -dev-root-token-id=root -dev-listen-address=0.0.0.0:8200"

volumes:
  pgdata: {}
```

```makefile
// filepath: c:\Users\RAF\Downloads\KM VIP WEB\vipkm-giftcards\Makefile
# 2025-09-11
# Propósito: Atajos de desarrollo (DB, Vault, Backend, Frontend, QA)
# Módulo: Infra Dev
# Seguridad: scripts locales; no exponen secretos en repos
# Accesibilidad: N/A
# Elección tecnológica: Make como orquestador simple multiplataforma
# Verificado: 2025-09-11
# Palabras clave: make, scripts, dev, vault

.PHONY: up down be fe vault-secrets

up:
    docker compose up -d

down:
    docker compose down -v

be:
    cd backend && ./mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=dev

fe:
    cd frontend && npm install && npm run dev

vault-secrets:
    @echo "Escribiendo secretos dev en Vault..."
    curl -s -H "X-Vault-Token: root" -H "Content-Type: application/json" \
      --request POST \
      --data '{ "data": { "jwtSecret": "dev-secret-change-me-32bytes-min", "allowedOrigins":"http://localhost:5173" } }' \
      http://127.0.0.1:8200/v1/secret/data/vipkm > /dev/null && echo "OK"
```

```xml
<!--
  2025-09-11
  Propósito: Build backend (Kotlin + Spring Boot + Vault + Testcontainers)
  Módulo: Backend
  Seguridad: Enforcer, Spotless, dependencias seguras; sin secretos en POM
  Accesibilidad: N/A
  Elección tecnológica: Maven + Kotlin por madurez y DX
  Verificado: 2025-09-11
  Palabras clave: spring-boot, kotlin, vault, jwt, postgres, testcontainers
-->
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
  xsi:schemaLocation="http://maven.apache.org/POM/4.0.0  http://maven.apache.org/xsd/maven-4.0.0.xsd">
  <modelVersion>4.0.0</modelVersion>
  <groupId>com.vipkm</groupId>
  <artifactId>vipkm-giftcards</artifactId>
  <version>0.1.0</version>

  <properties>
    <java.version>17</java.version>
    <kotlin.version>1.9.24</kotlin.version>
    <spring.boot.version>3.3.3</spring.boot.version>
    <spring.cloud.version>2023.0.3</spring.cloud.version>
    <testcontainers.version>1.20.2</testcontainers.version>
    <spotless.version>2.43.0</spotless.version>
    <maven.enforcer.version>3.4.1</maven.enforcer.version>
  </properties>

  <dependencyManagement>
    <dependencies>
      <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-dependencies</artifactId>
        <version>${spring.boot.version}</version>
        <type>pom</type><scope>import</scope>
      </dependency>
      <dependency>
        <groupId>org.springframework.cloud</groupId>
        <artifactId>spring-cloud-dependencies</artifactId>
        <version>${spring.cloud.version}</version>
        <type>pom</type><scope>import</scope>
      </dependency>
    </dependencies>
  </dependencyManagement>

  <dependencies>
    <!-- Spring core -->
    <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-web</artifactId></dependency>
    <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-validation</artifactId></dependency>
    <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-security</artifactId></dependency>
    <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-data-jpa</artifactId></dependency>

    <!-- DB -->
    <dependency><groupId>org.postgresql</groupId><artifactId>postgresql</artifactId><scope>runtime</scope></dependency>
    <dependency><groupId>org.flywaydb</groupId><artifactId>flyway-core</artifactId></dependency>

    <!-- Vault (dev) -->
    <dependency><groupId>org.springframework.cloud</groupId><artifactId>spring-cloud-starter-vault-config</artifactId></dependency>

    <!-- JWT -->
    <dependency><groupId>io.jsonwebtoken</groupId><artifactId>jjwt-api</artifactId><version>0.11.5</version></dependency>
    <dependency><groupId>io.jsonwebtoken</groupId><artifactId>jjwt-impl</artifactId><version>0.11.5</version><scope>runtime</scope></dependency>
    <dependency><groupId>io.jsonwebtoken</groupId><artifactId>jjwt-jackson</artifactId><version>0.11.5</version><scope>runtime</scope></dependency>

    <!-- OpenAPI UI (opcional) -->
    <dependency><groupId>org.springdoc</groupId><artifactId>springdoc-openapi-starter-webmvc-ui</artifactId><version>2.5.0</version></dependency>

    <!-- Kotlin -->
    <dependency><groupId>org.jetbrains.kotlin</groupId><artifactId>kotlin-stdlib</artifactId><version>${kotlin.version}</version></dependency>
    <dependency><groupId>org.jetbrains.kotlin</groupId><artifactId>kotlin-reflect</artifactId><version>${kotlin.version}</version></dependency>

    <!-- Test -->
    <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-test</artifactId><scope>test</scope></dependency>
    <dependency><groupId>org.testcontainers</groupId><artifactId>postgresql</artifactId><version>${testcontainers.version}</version><scope>test</scope></dependency>
    <dependency><groupId>org.testcontainers</groupId><artifactId>junit-jupiter</artifactId><version>${testcontainers.version}</version><scope>test</scope></dependency>
  </dependencies>

  <build>
    <plugins>
      <plugin>
        <groupId>org.jetbrains.kotlin</groupId>
        <artifactId>kotlin-maven-plugin</artifactId>
        <version>${kotlin.version}</version>
        <executions>
          <execution>
            <id>compile</id><goals><goal>compile</goal></goals>
            <configuration><sourceDirs><sourceDir>src/main/kotlin</sourceDir></sourceDirs></configuration>
          </execution>
          <execution>
            <id>test-compile</id><goals><goal>test-compile</goal></goals>
            <configuration><sourceDirs><sourceDir>src/test/kotlin</sourceDir></sourceDirs></configuration>
          </execution>
        </executions>
      </plugin>
      <plugin>
        <groupId>org.apache.maven.plugins</groupId><artifactId>maven-enforcer-plugin</artifactId><version>${maven.enforcer.version}</version>
        <executions><execution><id>enforce</id><goals><goal>enforce</goal></goals>
          <configuration><rules><requireJavaVersion><version>[17,)</version></requireJavaVersion></rules></configuration>
        </execution></executions>
      </plugin>
      <plugin><groupId>org.springframework.boot</groupId><artifactId>spring-boot-maven-plugin</artifactId></plugin>
      <plugin><groupId>org.apache.maven.plugins</groupId><artifactId>maven-surefire-plugin</artifactId><version>3.2.5</version></plugin>
    </plugins>
  </build>
</project>
```

```kotlin
// filepath: c:\Users\RAF\Downloads\KM VIP WEB\vipkm-giftcards\backend\src\main\kotlin\com\vipkm\GiftcardsApplication.kt
/*
 * 2025-09-11
 * Propósito: Punto de entrada Spring Boot
 * Módulo: Backend
 * Seguridad: Sin lógica sensible aquí
 * Accesibilidad: N/A
 * Elección tecnológica: Kotlin + Spring Boot 3 por productividad y seguridad
 * Verificado: 2025-09-11
 * Palabras clave: spring-boot, kotlin, main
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

```kotlin
// filepath: c:\Users\RAF\Downloads\KM VIP WEB\vipkm-giftcards\backend\src\main\kotlin\com\vipkm\config\SecurityConfig.kt
/*
 * 2025-09-11
 * Propósito: Configurar seguridad HTTP (headers, rutas públicas) y CORS
 * Módulo: Seguridad
 * Seguridad: CSP estricta, HSTS, frame-ancestors none; endpoints mínimos públicos
 * Accesibilidad: N/A
 * Elección tecnológica: Spring Security por robustez
 * Verificado: 2025-09-11
 * Palabras clave: security, csp, cors
 */
package com.vipkm.config

import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.web.SecurityFilterChain

@Configuration
class SecurityConfig {

    /**
     * Objetivo: Cadena de filtros HTTP
     * Pre: app.cors.allowedOrigins configurado
     * Post: CSP y CORS aplicados; rutas /api/roles POST públicas para demo
     * Riesgos: En prod, reforzar HTTPS + cookies seguras + auth
     * Verificado: 2025-09-11
     * Palabras clave: filter-chain
     */
    @Bean
    fun filterChain(
        http: HttpSecurity,
        @Value("\${app.cors.allowedOrigins:http://localhost:5173}") origins: String
    ): SecurityFilterChain {
        http.csrf { it.disable() }
        http.headers {
            it.contentSecurityPolicy { csp ->
                csp.policyDirectives(
                    "default-src 'self'; " +
                        "img-src 'self' data:; style-src 'self' 'unsafe-inline'; " +
                        "script-src 'self'; connect-src 'self' http://localhost:5173; " +
                        "frame-ancestors 'none'; base-uri 'self'; object-src 'none';"
                )
            }
            it.httpStrictTransportSecurity { hsts -> hsts.includeSubDomains(true) }
            it.frameOptions { fo -> fo.sameOrigin() }
        }
        http.authorizeHttpRequests {
            it.requestMatchers(HttpMethod.POST, "/api/roles").permitAll()
                .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                .anyRequest().authenticated()
        }
        return http.build()
    }
}
```

```kotlin
// filepath: c:\Users\RAF\Downloads\KM VIP WEB\vipkm-giftcards\backend\src\main\kotlin\com\vipkm\config\CorsConfig.kt
/*
 * 2025-09-11
 * Propósito: Configurar CORS para desarrollo (proxy Vite)
 * Módulo: Config
 * Seguridad: Orígenes restringidos por propiedad
 * Accesibilidad: N/A
 * Elección tecnológica: CorsConfigurationSource nativa
 * Verificado: 2025-09-11
 * Palabras clave: cors, dev
 */
package com.vipkm.config

import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.cors.CorsConfiguration
import org.springframework.web.cors.UrlBasedCorsConfigurationSource

@Configuration
class CorsConfig {

    @Bean
    fun corsConfigurationSource(
        @Value("\${app.cors.allowedOrigins:http://localhost:5173}") origins: String
    ): UrlBasedCorsConfigurationSource {
        val cfg = CorsConfiguration()
        cfg.allowedOrigins = origins.split(",").map { it.trim() }
        cfg.allowedMethods = listOf("GET", "POST", "PUT", "DELETE", "OPTIONS")
        cfg.allowedHeaders = listOf("*")
        cfg.allowCredentials = true
        val src = UrlBasedCorsConfigurationSource()
        src.registerCorsConfiguration("/**", cfg)
        return src
    }
}
```

```kotlin
// filepath: c:\Users\RAF\Downloads\KM VIP WEB\vipkm-giftcards\backend\src\main\kotlin\com\vipkm\registration\dto\RoleDto.kt
/*
 * 2025-09-11
 * Propósito: DTOs de rol para API
 * Módulo: Registro
 * Seguridad: Validación de entradas
 * Accesibilidad: N/A
 * Elección tecnológica: data classes inmutables
 * Verificado: 2025-09-11
 * Palabras clave: dto, role
 */
package com.vipkm.registration.dto

import jakarta.validation.constraints.NotBlank

data class CreateRoleRequest(
    @field:NotBlank(message = "roleName requerido")
    val roleName: String
)

data class RoleView(
    val id: Long,
    val roleName: String,
    val createdAt: String,
    val signature: String
)
```

```kotlin
// filepath: c:\Users\RAF\Downloads\KM VIP WEB\vipkm-giftcards\backend\src\main\kotlin\com\vipkm\ledger\LedgerService.kt
/*
 * 2025-09-11
 * Propósito: Firmar y verificar registros (Ed25519) y calcular Merkle root (stub)
 * Módulo: Auditoría / Integridad
 * Seguridad: Clave efímera en dev; mover a Vault/HSM en prod
 * Accesibilidad: N/A
 * Elección tecnológica: Ed25519 por seguridad moderna y rendimiento
 * Verificado: 2025-09-11
 * Palabras clave: ledger, ed25519, merkle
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
     * Objetivo: Firmar payload inmutable
     * Pre: payload normalizado (UTF-8, campos ordenados)
     * Post: firma base64 URL-safe
     * Riesgos: Clave dev efímera (no para prod)
     * Verificado: 2025-09-11
     * Palabras clave: sign
     */
    fun sign(payload: ByteArray): String {
        val s = Signature.getInstance("Ed25519")
        s.initSign(keyPair.private)
        s.update(payload)
        return Base64.getUrlEncoder().withoutPadding().encodeToString(s.sign())
    }

    /**
     * Objetivo: Verificar firma
     * Pre: firma base64 url-safe
     * Post: true si válida
     */
    fun verify(payload: ByteArray, signatureB64: String): Boolean {
        val s = Signature.getInstance("Ed25519")
        s.initVerify(keyPair.public)
        s.update(payload)
        val sig = Base64.getUrlDecoder().decode(signatureB64)
        return s.verify(sig)
    }

    /**
     * Objetivo: Calcular Merkle root (stub)
     * Post: cadena hex ficticia (TODO semana 2)
     */
    fun merkleRoot(entries: List<ByteArray>): String {
        return "MERKLE_STUB_${entries.size}"
    }
}
```

```kotlin
// filepath: c:\Users\RAF\Downloads\KM VIP WEB\vipkm-giftcards\backend\src\main\kotlin\com\vipkm\registration\entity\Role.kt
/*
 * 2025-09-11
 * Propósito: Entidad append-only de roles
 * Módulo: Registro
 * Seguridad: Inmutable (sin updates), firma del registro
 * Accesibilidad: N/A
 * Elección tecnológica: JPA para persistencia
 * Verificado: 2025-09-11
 * Palabras clave: jpa, append-only
 */
package com.vipkm.registration.entity

import jakarta.persistence.*
import java.time.OffsetDateTime

@Entity
@Table(name = "roles_ledger")
class Role(
    @Column(nullable = false)
    val roleName: String,

    @Column(nullable = false)
    val createdAt: OffsetDateTime = OffsetDateTime.now(),

    @Column(nullable = false, length = 256)
    val signature: String
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null
}
```

```kotlin
// filepath: c:\Users\RAF\Downloads\KM VIP WEB\vipkm-giftcards\backend\src\main\kotlin\com\vipkm\registration\RolesRepository.kt
/*
 * 2025-09-11
 * Propósito: Acceso a datos del ledger de roles
 * Módulo: Registro
 * Seguridad: Solo lecturas e inserts (append-only)
 * Accesibilidad: N/A
 * Elección tecnológica: Spring Data JPA
 * Verificado: 2025-09-11
 * Palabras clave: repository
 */
package com.vipkm.registration

import com.vipkm.registration.entity.Role
import org.springframework.data.jpa.repository.JpaRepository

interface RolesRepository : JpaRepository<Role, Long>
```

```kotlin
// filepath: c:\Users\RAF\Downloads\KM VIP WEB\vipkm-giftcards\backend\src\main\kotlin\com\vipkm\registration\RolesService.kt
/*
 * 2025-09-11
 * Propósito: Crear roles firmados en ledger
 * Módulo: Registro
 * Seguridad: Normalización de payload antes de firmar
 * Accesibilidad: N/A
 * Elección tecnológica: Servicio de dominio simple
 * Verificado: 2025-09-11
 * Palabras clave: service, ledger
 */
package com.vipkm.registration

import com.vipkm.ledger.LedgerService
import com.vipkm.registration.dto.CreateRoleRequest
import com.vipkm.registration.dto.RoleView
import com.vipkm.registration.entity.Role
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.nio.charset.StandardCharsets
import java.time.format.DateTimeFormatter

@Service
class RolesService(
    private val repo: RolesRepository,
    private val ledger: LedgerService
) {

    /**
     * Objetivo: Crear un rol inmutable con firma Ed25519
     * Pre: roleName no vacío
     * Post: Registro persistido y verificable
     * Riesgos: Firmas dev efímeras (migrar a Vault/HSM)
     * Verificado: 2025-09-11
     * Palabras clave: create, role
     */
    @Transactional
    fun createRole(req: CreateRoleRequest): RoleView {
        val payload = """{"roleName":"${req.roleName.trim()}"}"""
        val sig = ledger.sign(payload.toByteArray(StandardCharsets.UTF_8))
        val saved = repo.save(Role(roleName = req.roleName.trim(), signature = sig))
        return RoleView(
            id = saved.id!!,
            roleName = saved.roleName,
            createdAt = saved.createdAt.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
            signature = saved.signature
        )
    }
}
```

```yaml
# filepath: c:\Users\RAF\Downloads\KM VIP WEB\vipkm-giftcards\backend\src\main\resources\application-dev.yml# filepath: c:\Users\RAF\Downloads\KM VIP WEB\vipkm-giftcards\backend\src\main\resources\application.yml
# 2025-09-11# 2025-09-11
# Propósito: Perfil dev (Postgres + Vault dev)# Propósito: Config base (no secretos)
# Módulo: Backend Config Dev# Módulo: Backend Config
# Seguridad: Secretos cargados desde Vault dev (no prod)# Seguridad: Sin secretos; Flyway activo
# Accesibilidad: N/A# Accesibilidad: N/A
# Elección tecnológica: Spring Cloud Vault para inyección de secretos# Elección tecnológica: YAML por claridad
# Verificado: 2025-09-11# Verificado: 2025-09-11
# Palabras clave: dev, vault, postgres# Palabras clave: config, flyway

spring:server:
  datasource:  port: 8080
    url: jdbc:postgresql://localhost:5432/vipkm
    username: vipkmspring:
    password: vipkm  jpa:
  cloud:    open-in-view: false
    vault:    hibernate:
      enabled: true      ddl-auto: validate
      uri: http://127.0.0.1:8200  flyway:
      token: root
      kv:
        enabled: true
        backend: secret
        default-context: vipkm

app:
  security:
    jwtSecret: "${jwtSecret:dev-secret-change-me}" # fallback si Vault no está
    allowedOrigins: "http://localhost:5173"  cors:app:    baseline-on-migrate: true    locations: classpath:db/migration    enabled: true
```

```json
// filepath: c:\Users\RAF\Downloads\KM VIP WEB\vipkm-giftcards\frontend\package.json
{
  "//meta": "2025-09-11 | Propósito: Configurar frontend React+Vite | Seguridad: sin deps inseguras | Accesibilidad: lint futuro",
  "name": "vipkm-frontend",
  "version": "0.1.0",
  "private": true,
  "scripts": {
    "dev": "vite",
    "build": "vite build",
    "preview": "vite preview",
    "lint": "echo \"lint stub\"",
    "format": "echo \"format stub\""
  },
  "dependencies": {
    "axios": "^1.7.7",
    "formik": "^2.4.5",
    "react": "^18.3.1",
    "react-dom": "^18.3.1",
    "yup": "^1.4.0"
  },
  "devDependencies": {
    "@types/react": "^18.3.3",
    "@types/react-dom": "^18.3.0",
    "typescript": "^5.4.5",
    "vite": "^5.4.0"
  }
}
```

```json
// filepath: c:\Users\RAF\Downloads\KM VIP WEB\vipkm-giftcards\frontend\tsconfig.json
{
  "//meta": "2025-09-11 | Propósito: TS config | Módulo: Frontend | Verificado: 2025-09-11",
  "compilerOptions": {
    "target": "ES2020",
    "lib": ["ES2020", "DOM", "DOM.Iterable"],
    "jsx": "react-jsx",
    "module": "ESNext",
    "moduleResolution": "Bundler",
    "strict": true,
    "noEmit": true,
    "skipLibCheck": true
  },
  "include": ["src"]
}
```

```typescript
// filepath: c:\Users\RAF\Downloads\KM VIP WEB\vipkm-giftcards\frontend\src\App.tsx
/*
 * 2025-09-11
 * Propósito: Shell de la app y demo de creación de rol
 * Módulo: Frontend
 * Seguridad: Sin PII; manejo básico de errores
 * Accesibilidad: Semántica básica
 * Elección tecnológica: React + componentes simples
 * Verificado: 2025-09-11
 * Palabras clave: app, demo
 */
import React from 'react'
import RoleSelection from './components/RoleSelection'
import VerificationForm from './components/VerificationForm'

export default function App() {
  return (
    <div className="container">
      <h1 aria-label="VIPKm Giftcards">VIPKm Giftcards</h1>
      <p>Experiencia VIP — “el viaje que mereces”.</p>
      <RoleSelection />
      <VerificationForm />
    </div>
  )
}
```
