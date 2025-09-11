/*
 * Propósito: endpoint de salud para pruebas de conectividad (/api/health).
 * Módulo: Backend demo
 * Seguridad: sin datos sensibles; GET público de ejemplo.
 * Accesibilidad: n/a (API).
 * Tech: Spring Web.
 * Verificación: 2025-09-11
 * Palabras clave: health, api, demo
 */
package com.example.demo.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController
public class HealthController {

    @GetMapping("/api/health")
    public Map<String, Object> health() {
        return Map.of("status", "UP", "service", "demo");
    }
}