package com.EnSe.Movienatic.controller;

import com.EnSe.Movienatic.dto.LoginDto;
import com.EnSe.Movienatic.dto.RegisterDto;
import com.EnSe.Movienatic.dto.UserDto;
import com.EnSe.Movienatic.security.AuthResponse;
import com.EnSe.Movienatic.security.RefreshRequest;
import com.EnSe.Movienatic.service.AuthService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // @Valid activa la validación del DTO (@NotBlank/@Email): si falla, la
    // excepción la recoge GlobalExceptionHandler -> 400.
    // Los errores de negocio (duplicado, credenciales mal) también los resuelve
    // el handler, así que aquí no hay try/catch
    @PostMapping("/register")
    public ResponseEntity<UserDto> register(@Valid @RequestBody RegisterDto registerDto) {
        UserDto created = authService.registrarUsuario(registerDto);
        // Devolvemos el usuario creado (sin contraseña) como JSON para que el
        // frontend pueda leer la respuesta sin errores de parseo.
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginDto loginDto) {
        AuthResponse authResponse = authService.login(loginDto);
        return ResponseEntity.ok(authResponse);
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(@RequestBody RefreshRequest request) {
        AuthResponse authResponse = authService.refreshAccessToken(request);
        return ResponseEntity.ok(authResponse);
    }
}
