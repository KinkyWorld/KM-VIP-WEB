# Lenguaje: Markdown | Propósito: Guía rápida + arquitectura | Fecha: 11-09-2025
# KM VIP WEB — Guía de proyecto

## Estructura
.
├─ backend/
│  ├─ java-backend/        # Spring Boot (Auth WebAuthn, JPA Postgres, Redis challenges)
│  └─ node-backend/        # (Opcional) prototipos anteriores
├─ frontend/               # Vite + React (Diseñador VIP + PDF)
├─ db/
│  └─ init/                # SQL init (01_schema.sql, 02_audit.sql, ...)
├─ monitoring/             # Prometheus + Grafana provisionados
├─ tools/                  # Scripts (reorganize.ps1, add-headers.ts)
├─ .github/workflows/      # CI (E2E Playwright)
└─ docker-compose.yml      # Orquestación dev

## Arranque rápido (Windows)
- docker compose up --build -d
- Frontend: http://localhost:5173 (Diseñador: /vip/designer)
- Backend métricas: http://localhost:8081/actuator/prometheus
- Grafana: http://localhost:3000 (Prometheus preconfigurado)

## Desarrollo local sin Docker
- Redis: docker run -d --name km-redis -p 6379:6379 redis:7
- Postgres: docker run -d --name km-pg -e POSTGRES_USER=km -e POSTGRES_PASSWORD=km -e POSTGRES_DB=kmvip -p 5432:5432 -v "%cd%\db\init":/docker-entrypoint-initdb.d postgres:16
- Backend: cd backend/java-backend && mvn spring-boot:run
- Frontend: cd frontend && npm i && npm run dev

## Tests E2E
- cd frontend
- npm i
- npx playwright install
- npm run test:e2e

## Versionado de config VIP
- PUT /api/vipcard/config/{key}  -> guarda y crea snapshot
- GET /api/vipcard/versions/{key}
- GET /api/vipcard/diff/{key}?from=1&to=2
- POST /api/vipcard/restore/{key}?version=X

## Infografía (arquitectura)
[Browser/React] ──HTTP──> [Spring Boot API]
   │                          ├─ WebAuthn (Yubico) + Redis (challenges)
   │                          ├─ JPA/Hibernate → Postgres (users, creds, config, audit)
   │                          ├─ VersionedConfig (snapshots + checksum + diff)
   │                          └─ Actuator/Micrometer → Prometheus → Grafana
   └─ html2canvas + jsPDF → Export PDF de tarjeta VIP

## Comentarios en el código
Se añaden cabeceras automáticas tipo:
 // Lenguaje: X | Propósito: Y | Fecha: dd-mm-aaaa
No afectan a la ejecución. Ejecuta:
 npx ts-node tools\add-headers.ts .