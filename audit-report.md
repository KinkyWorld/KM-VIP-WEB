# Informe de auditoría KM VIP WEB

*Fecha:* 09/11/2025 09:15:39
*Raíz:* C:\Users\RAF\Downloads\KM VIP WEB

## Resultado: 26 OK · 4 KO

- [OK] OK dir: backend\java-backend
- [OK] OK dir: frontend
- [OK] OK dir: db\init
- [OK] OK dir: monitoring
- [OK] OK dir: tools
- [OK] OK dir: .github\workflows
- [KO] POM: falta spring-boot-starter-web
- [OK] POM: dependencia spring-boot-starter-data-jpa presente
- [KO] POM: falta spring-boot-starter-cache
- [KO] POM: falta com.github.ben-manes:caffeine
- [OK] POM: dependencia io.micrometer presente
- [KO] POM: falta com.networknt:json-schema-validator
- [OK] application-dev.properties presente
- [OK] application-prod.properties presente
- [OK] SecurityConfig: CSP configurada
- [OK] DB init: 02_audit.sql presente
- [OK] DB init: 03_giftcard.sql presente
- [OK] DB init: 04_profiles.sql presente
- [OK] Grafana: webauthn.json presente
- [OK] Grafana: giftcard.json presente
- [OK] Grafana: dashboards.yml presente
- [OK] frontend/package.json presente
- [OK] vite.config.ts presente
- [OK] frontend/index.html presente
- [OK] src/main.tsx presente
- [OK] AppLayout.tsx presente
- [OK] E2E workflow base correcto
- [OK] Dockerfile backend presente
- [OK] Dockerfile frontend presente
- [OK] theme.css presente
