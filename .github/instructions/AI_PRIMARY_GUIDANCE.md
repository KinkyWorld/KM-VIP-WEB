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
