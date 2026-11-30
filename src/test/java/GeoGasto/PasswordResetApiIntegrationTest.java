package GeoGasto;

import GeoGasto.domain.service.PasswordResetService;
import GeoGasto.persistence.entity.PasswordResetToken;
import GeoGasto.persistence.entity.User;
import GeoGasto.persistence.repository.PasswordResetTokenRepository;
import GeoGasto.persistence.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.annotation.DirtiesContext;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SuppressWarnings({"rawtypes", "unchecked"})
@AutoConfigureTestRestTemplate
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class PasswordResetApiIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordResetTokenRepository tokenRepository;

    @Test
    void emailInexistenteNoRevelaSiExiste() {
        ResponseEntity<Map> response = restTemplate.postForEntity(
                "/api/auth/forgot-password",
                Map.of("email", "noexiste-" + UUID.randomUUID() + "@test.com"),
                Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void resetRechazaTokenInvalido() {
        ResponseEntity<Map> response = restTemplate.postForEntity(
                "/api/auth/reset-password",
                Map.of("token", "token-invalido", "newPassword", "nueva12345"),
                Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void resetValidoCambiaLaPassword() {
        String email = "reset-" + UUID.randomUUID() + "@test.com";
        String tokenAnterior = registrar(email);
        User user = userRepository.findByEmailIgnoreCase(email).orElseThrow();

        String rawToken = "token-" + UUID.randomUUID();
        tokenRepository.save(PasswordResetToken.builder()
                .user(user)
                .tokenHash(PasswordResetService.hashToken(rawToken))
                .expiresAt(LocalDateTime.now().plusMinutes(30))
                .build());

        ResponseEntity<Map> reset = restTemplate.postForEntity(
                "/api/auth/reset-password",
                Map.of("token", rawToken, "newPassword", "nueva12345"),
                Map.class);
        assertThat(reset.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

        // Los JWT emitidos antes del restablecimiento dejan de ser válidos.
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(tokenAnterior);
        ResponseEntity<Map> conTokenAnterior = restTemplate.exchange(
                "/api/auth/me", HttpMethod.GET, new HttpEntity<>(headers), Map.class);
        assertThat(conTokenAnterior.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);

        ResponseEntity<Map> oldLogin = restTemplate.postForEntity(
                "/api/auth/login",
                Map.of("email", email, "password", "secreto123"),
                Map.class);
        assertThat(oldLogin.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);

        ResponseEntity<Map> newLogin = restTemplate.postForEntity(
                "/api/auth/login",
                Map.of("email", email, "password", "nueva12345"),
                Map.class);
        assertThat(newLogin.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void cambioDePasswordInvalidaTokensDeRecuperacionPendientes() {
        String email = "reset-invalidado-" + UUID.randomUUID() + "@test.com";
        String token = registrar(email);
        User user = userRepository.findByEmailIgnoreCase(email).orElseThrow();

        String rawToken = "token-" + UUID.randomUUID();
        tokenRepository.save(PasswordResetToken.builder()
                .user(user)
                .tokenHash(PasswordResetService.hashToken(rawToken))
                .expiresAt(LocalDateTime.now().plusMinutes(30))
                .build());

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        Map<String, Object> cambio = Map.of(
                "currentPassword", "secreto123",
                "newPassword", "nueva12345");
        ResponseEntity<Map> cambioPassword = restTemplate.exchange(
                "/api/auth/me/password", HttpMethod.PUT,
                new HttpEntity<>(cambio, headers), Map.class);
        assertThat(cambioPassword.getStatusCode()).isEqualTo(HttpStatus.OK);

        ResponseEntity<Map> reset = restTemplate.postForEntity(
                "/api/auth/reset-password",
                Map.of("token", rawToken, "newPassword", "otraClave123"),
                Map.class);
        assertThat(reset.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    private String registrar(String email) {
        Map<String, Object> body = Map.of(
                "email", email,
                "password", "secreto123",
                "nombre", "Usuario Reset",
                "moneda", "PEN",
                "timezone", "America/Lima");
        ResponseEntity<Map> response = restTemplate.postForEntity("/api/auth/register", body, Map.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        return (String) response.getBody().get("token");
    }
}
