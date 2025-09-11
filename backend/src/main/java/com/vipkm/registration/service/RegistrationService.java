package com.vipkm.registration.service;

import com.vipkm.registration.dto.*;
import com.vipkm.registration.entity.OtpCode;
import com.vipkm.registration.entity.User;
import com.vipkm.registration.repository.OtpRepository;
import com.vipkm.registration.repository.UserRepository;
import com.vipkm.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class RegistrationService {
  private final UserRepository users;
  private final OtpRepository otps;
  private final PasswordEncoder encoder;
  private final JwtUtil jwt;

  public User createOrReuseDraftUser(String role) {
    var user = User.builder().role(role).build();
    return users.save(user);
  }

  public void saveTraveler(TravelerDto dto) {
    var u = users.findById(dto.userId()).orElseThrow();
    u.setNameOrNick(dto.nameOrNick());
    u.setEmail(dto.email());
    u.setPasswordHash(encoder.encode(dto.password()));
    u.setAge(dto.age());
    u.setTravelPin(dto.travelPin());     // In prod: store hashed
    u.setSecretWord(dto.secretWord());   // In prod: store hashed
    users.save(u);
  }

  public void saveDriver(DriverDto dto) {
    var u = users.findById(dto.userId()).orElseThrow();
    u.setNameOrNick(dto.nameOrNick());
    u.setEmail(dto.email());
    u.setPasswordHash(encoder.encode(dto.password()));
    u.setLicenseStatus(dto.licenseStatus());
    u.setHasFormalPhoto(dto.hasFormalPhoto());
    u.setHasVehiclePhotos(dto.hasVehiclePhotos());
    users.save(u);
  }

  public void saveProvider(ProviderDto dto) {
    var u = users.findById(dto.userId()).orElseThrow();
    // Simplified mapping into user record; in prod create Provider entity
    u.setNameOrNick(dto.companyName() + " / " + dto.contactPerson());
    u.setEmail(dto.corporateEmail());
    users.save(u);
  }

  public void sendOtp(SendOtpDto dto) {
    var code = "%04d".formatted(ThreadLocalRandom.current().nextInt(0, 10000));
    var expires = LocalDateTime.now().plusMinutes(10);
    otps.save(OtpCode.builder().userId(dto.userId()).code(code).expiresAt(expires).build());
    // In prod: integrate SMS/Email provider. For dev, log to console:
    System.out.println("DEV OTP for user " + dto.userId() + " = " + code);
  }

  public TokenDto confirmOtp(ConfirmOtpDto dto) {
    var found = otps.findFirstByUserIdAndCodeAndExpiresAtAfter(dto.userId(), dto.code(), LocalDateTime.now())
      .orElseThrow(() -> new IllegalArgumentException("Invalid or expired OTP"));
    var u = users.findById(dto.userId()).orElseThrow();
    var token = jwt.generateToken("uid:" + u.getId());
    u.setAuthToken(token);
    users.save(u);
    // Optionally delete OTP:
    otps.delete(found);
    return new TokenDto(token, u.getId());
  }
}