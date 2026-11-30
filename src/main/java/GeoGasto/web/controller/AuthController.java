package GeoGasto.web.controller;

import GeoGasto.domain.dto.auth.AuthResponse;
import GeoGasto.domain.dto.auth.ChangePasswordRequest;
import GeoGasto.domain.dto.auth.DeleteAccountRequest;
import GeoGasto.domain.dto.auth.ForgotPasswordRequest;
import GeoGasto.domain.dto.auth.LoginRequest;
import GeoGasto.domain.dto.auth.ResetPasswordRequest;
import GeoGasto.domain.dto.auth.RegisterRequest;
import GeoGasto.domain.dto.auth.UpdateProfileRequest;
import GeoGasto.domain.dto.auth.UserProfileResponse;
import GeoGasto.domain.service.AccountService;
import GeoGasto.domain.service.AuthService;
import GeoGasto.domain.service.PasswordResetService;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final AccountService accountService;
    private final PasswordResetService passwordResetService;

    @SecurityRequirements
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @SecurityRequirements
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @SecurityRequirements
    @PostMapping("/forgot-password")
    public ResponseEntity<Map<String, String>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request
    ) {
        passwordResetService.solicitar(request.getEmail());
        return ResponseEntity.ok(Map.of(
                "message", "Si el email está registrado, te enviamos un enlace para recuperar tu contraseña."));
    }

    @SecurityRequirements
    @PostMapping("/reset-password")
    public ResponseEntity<Void> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        passwordResetService.restablecer(request.getToken(), request.getNewPassword());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    public ResponseEntity<UserProfileResponse> perfil(Authentication auth) {
        return ResponseEntity.ok(authService.perfil(auth.getName()));
    }

    @PutMapping("/me")
    public ResponseEntity<UserProfileResponse> actualizarPerfil(
            Authentication auth,
            @Valid @RequestBody UpdateProfileRequest request
    ) {
        return ResponseEntity.ok(authService.actualizarPerfil(auth.getName(), request));
    }

    @PutMapping("/me/password")
    public ResponseEntity<AuthResponse> cambiarPassword(
            Authentication auth,
            @Valid @RequestBody ChangePasswordRequest request
    ) {
        return ResponseEntity.ok(authService.cambiarPassword(auth.getName(), request));
    }

    @DeleteMapping("/me")
    public ResponseEntity<Void> eliminarCuenta(
            Authentication auth,
            @Valid @RequestBody DeleteAccountRequest request
    ) {
        accountService.eliminar(auth.getName(), request.getCurrentPassword());
        return ResponseEntity.noContent().build();
    }
}
