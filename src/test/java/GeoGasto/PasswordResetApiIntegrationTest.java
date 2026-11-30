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
import org.springframework.http.HttpStatus;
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
        registrar(email);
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

    private void registrar(String email) {
        Map<String, Object> body = Map.of(
                "email", email,
                "password", "secreto123",
                "nombre", "Usuario Reset",
                "moneda", "PEN",
                "timezone", "America/Lima");
        ResponseEntity<Map> response = restTemplate.postForEntity("/api/auth/register", body, Map.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
    }
}
