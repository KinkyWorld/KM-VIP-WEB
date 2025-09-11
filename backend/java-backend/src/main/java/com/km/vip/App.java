// Lenguaje: Java | Propósito: Arranque + Scheduling + Caching | Fecha: 11-09-2025
package com.km.vip;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableScheduling
@EnableCaching
public class App {
  public static void main(String[] args) { SpringApplication.run(App.class, args); }
}