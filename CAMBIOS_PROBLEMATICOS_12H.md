# CAMBIOS PROBLEMÁTICOS - ÚLTIMAS 12 HORAS
# Fecha: 11-09-2025
# Commit: 2d0d02e

## ANÁLISIS DE PROBLEMAS DETECTADOS:

### 1. ESTRUCTURA DE DIRECTORIOS DUPLICADA
- Se creó una estructura duplicada `km-vip-web/frontend/` que conflicta con `frontend/`
- Archivos duplicados en ambas ubicaciones causan confusión

### 2. CONFIGURACIÓN VITE PROBLEMÁTICA
- `frontend/vite.config.ts` tiene 377 líneas (excesivamente complejo)
- Configuración puede estar causando problemas de build/dev

### 3. ARCHIVOS JAVA EN FRONTEND
- `frontend/HealthController.java` no debería estar en frontend
- Mezcla de tecnologías en directorios incorrectos

### 4. MÚLTIPLES BACKENDS
- `backend/java-backend/` (Spring Boot - correcto)
- `backend/node-backend/` (Node.js - duplicado/obsoleto)
- Conflicto entre dos implementaciones

### 5. CONFIGURACIONES DOCKER MÚLTIPLES
- `docker-compose.yml`, `compose.yaml`, `compose.debug.yaml`
- Múltiples configuraciones pueden causar conflictos

## ARCHIVOS CRÍTICOS A REVISAR:
1. frontend/vite.config.ts (377 líneas - muy complejo)
2. frontend/package.json (dependencias)
3. docker-compose.yml (orquestación)
4. backend/java-backend/pom.xml (dependencias Java)

## PLAN DE RESTAURACIÓN:
1. Limpiar estructura duplicada km-vip-web/
2. Simplificar vite.config.ts
3. Mover archivos Java fuera de frontend/
4. Consolidar configuración Docker
5. Eliminar backend/node-backend/ obsoleto