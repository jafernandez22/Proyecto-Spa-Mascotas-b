package com.example.spamascotas.controller;

import com.example.spamascotas.dto.request.AuthRequest;
import com.example.spamascotas.dto.request.LoginWithCodeRequest;
import com.example.spamascotas.dto.request.RegisterClienteRequest;
import com.example.spamascotas.dto.request.SendCodeRequest;
import com.example.spamascotas.dto.response.ApiResponse;
import com.example.spamascotas.dto.response.AuthResponse;
import com.example.spamascotas.dto.response.PasswordStrengthResponse;
import com.example.spamascotas.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/auth/login")
    public ResponseEntity<AuthResponse> login(
            @RequestBody @Valid AuthRequest request,
            HttpServletRequest httpRequest) {
        return ResponseEntity.ok(authService.login(request, httpRequest));
    }

    @PostMapping("/auth/register")
    public ResponseEntity<ApiResponse> registrarCliente(
            @RequestBody @Valid RegisterClienteRequest request,
            HttpServletRequest httpRequest) {
        authService.registrarCliente(request, httpRequest);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Cuenta creada. Revisa tu correo para activar tu cuenta antes de iniciar sesión."));
    }

    @GetMapping("/auth/activate")
    public ResponseEntity<ApiResponse> activarCuenta(
            @RequestParam String token,
            HttpServletRequest httpRequest) {
        authService.activarCuenta(token, httpRequest);
        return ResponseEntity.ok(ApiResponse.success("Cuenta activada correctamente. Ya puedes iniciar sesión."));
    }

    @PostMapping("/auth/logout")
    public ResponseEntity<ApiResponse> logout(
            @RequestHeader("Authorization") String authHeader,
            HttpServletRequest httpRequest) {
        String token = authHeader.substring(7);
        authService.logout(token, httpRequest);
        return ResponseEntity.ok(ApiResponse.success("Sesión cerrada correctamente."));
    }

    // ═══════════════════════════════════════════════════════════════════════
    // LOGIN POR CÓDIGO DE VERIFICACIÓN
    // ═══════════════════════════════════════════════════════════════════════

    @GetMapping("/auth/password-strength")
    public ResponseEntity<PasswordStrengthResponse> passwordStrength(
            @RequestParam String password) {
        return ResponseEntity.ok(authService.calcularFortaleza(password));
    }

    @PostMapping("/auth/send-code")
    public ResponseEntity<ApiResponse> sendCode(
            @RequestBody @Valid SendCodeRequest request) {
        authService.solicitarCodigoLogin(request.getEmail());
        return ResponseEntity.ok(ApiResponse.success("Código enviado a tu correo (válido por 5 minutos)."));
    }

    @PostMapping("/auth/login-with-code")
    public ResponseEntity<AuthResponse> loginWithCode(
            @RequestBody @Valid LoginWithCodeRequest request,
            HttpServletRequest httpRequest) {
        return ResponseEntity.ok(
                authService.loginConCodigo(request.getEmail(), request.getCodigo(), httpRequest));
    }

    // ═══════════════════════════════════════════════════════════════════════
    // OBTENER USUARIO ACTUAL (desde token)
    // ═══════════════════════════════════════════════════════════════════════

    @GetMapping("/auth/me")
    public ResponseEntity<AuthResponse.UserData> getCurrentUser(
            @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        return ResponseEntity.ok(authService.getCurrentUser(token));
    }
}