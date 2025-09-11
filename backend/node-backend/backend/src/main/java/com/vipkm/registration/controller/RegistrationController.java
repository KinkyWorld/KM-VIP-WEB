package com.vipkm.registration.controller;

import com.vipkm.registration.dto.*;
import com.vipkm.registration.entity.User;
import com.vipkm.registration.service.RegistrationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/register")
@RequiredArgsConstructor
public class RegistrationController {

  private final RegistrationService svc;

  @PostMapping("/role")
  public ResponseEntity<User> selectRole(@Valid @RequestBody RoleDto dto) {
    var created = svc.createOrReuseDraftUser(dto.role());
    return ResponseEntity.ok(created);
  }

  @PostMapping("/traveler")
  public ResponseEntity<Void> traveler(@Valid @RequestBody TravelerDto dto) {
    svc.saveTraveler(dto);
    return ResponseEntity.ok().build();
  }

  @PostMapping("/driver")
  public ResponseEntity<Void> driver(@Valid @RequestBody DriverDto dto) {
    svc.saveDriver(dto);
    return ResponseEntity.ok().build();
  }

  @PostMapping("/provider")
  public ResponseEntity<Void> provider(@Valid @RequestBody ProviderDto dto) {
    svc.saveProvider(dto);
    return ResponseEntity.ok().build();
  }

  @PostMapping("/send-otp")
  public ResponseEntity<Void> sendOtp(@Valid @RequestBody SendOtpDto dto) {
    svc.sendOtp(dto);
    return ResponseEntity.ok().build();
  }

  @PostMapping("/confirm-otp")
  public ResponseEntity<TokenDto> confirmOtp(@Valid @RequestBody ConfirmOtpDto dto) {
    return ResponseEntity.ok(svc.confirmOtp(dto));
  }
}