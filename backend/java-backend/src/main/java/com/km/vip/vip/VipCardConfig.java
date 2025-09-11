// Lenguaje: Java (JPA) | Propósito: Config materializada de la tarjeta VIP | Fecha: 11-09-2025
package com.km.vip.vip;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity @Table(name="vip_card_config")
public class VipCardConfig {
  @Id @GeneratedValue private UUID id;
  @Column(name="cfg_key", nullable=false, unique=true) private String key;
  @Column(name="display_name", nullable=false) private String displayName;
  @Column(name="gradient_from", nullable=false) private String gradientFrom;
  @Column(name="gradient_to", nullable=false) private String gradientTo;
  @Column(nullable=false) private String accent;
  @Column(name="font_family", nullable=false) private String fontFamily;
  @Column(name="perks_json", nullable=false, length=20000) private String perksJson;
  @Column(name="limits_json", nullable=false, length=20000) private String limitsJson;
  @Column(name="updated_at", nullable=false) private Instant updatedAt = Instant.now();

  // getters/setters omitidos por brevedad
  public String getKey(){return key;} public void setKey(String k){this.key=k;}
  public String getDisplayName(){return displayName;} public void setDisplayName(String v){this.displayName=v;}
  public String getGradientFrom(){return gradientFrom;} public void setGradientFrom(String v){this.gradientFrom=v;}
  public String getGradientTo(){return gradientTo;} public void setGradientTo(String v){this.gradientTo=v;}
  public String getAccent(){return accent;} public void setAccent(String v){this.accent=v;}
  public String getFontFamily(){return fontFamily;} public void setFontFamily(String v){this.fontFamily=v;}
  public String getPerksJson(){return perksJson;} public void setPerksJson(String v){this.perksJson=v;}
  public String getLimitsJson(){return limitsJson;} public void setLimitsJson(String v){this.limitsJson=v;}
}