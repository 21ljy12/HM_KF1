package com.campus.portal.controller;

import com.campus.portal.dto.ApiMessage;
import com.campus.portal.dto.LoginRequest;
import com.campus.portal.dto.LoginResponse;
import com.campus.portal.repository.UserAccountRepository;
import com.campus.portal.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
  private final UserAccountRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;

  public AuthController(UserAccountRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
    this.jwtService = jwtService;
  }

  @PostMapping("/login")
  public ResponseEntity<?> login(@RequestBody LoginRequest request) {
    return userRepository.findByStudentId(request.studentId())
        .filter(user -> passwordEncoder.matches(request.password(), user.getPasswordHash()))
        .<ResponseEntity<?>>map(user -> ResponseEntity.ok(new LoginResponse(jwtService.generateToken(user.getStudentId()), "Bearer", user.getStudentId())))
        .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ApiMessage("学号或密码错误")));
  }
}
