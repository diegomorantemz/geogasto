package GeoGasto;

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

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SuppressWarnings({"rawtypes", "unchecked"})
@AutoConfigureTestRestTemplate
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class AccountDeletionApiIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private UserRepository userRepository;

    @Test
    void eliminaLaCuentaYLosDatosRelacionados() {
        String email = "delete-" + UUID.randomUUID() + "@test.com";
        String token = registrar(email);
        long categoriaId = crearCategoria(token);

        crearGasto(token, categoriaId);
        crearPresupuesto(token, categoriaId);
        crearRecurrente(token, categoriaId);

        ResponseEntity<Void> delete = restTemplate.exchange(
                "/api/auth/me", HttpMethod.DELETE,
                conToken(token, Map.of("currentPassword", "secreto123")), Void.class);

        assertThat(delete.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertThat(userRepository.findByEmailIgnoreCase(email)).isEmpty();

        ResponseEntity<Map> login = restTemplate.postForEntity(
                "/api/auth/login",
                Map.of("email", email, "password", "secreto123"),
                Map.class);
        assertThat(login.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void noEliminaLaCuentaSinLaPasswordCorrecta() {
        String email = "delete-safe-" + UUID.randomUUID() + "@test.com";
        String token = registrar(email);

        ResponseEntity<Map> sinPassword = restTemplate.exchange(
                "/api/auth/me", HttpMethod.DELETE, conToken(token), Map.class);
        assertThat(sinPassword.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);

        ResponseEntity<Map> incorrecta = restTemplate.exchange(
                "/api/auth/me", HttpMethod.DELETE,
                conToken(token, Map.of("currentPassword", "otraClave123")), Map.class);
        assertThat(incorrecta.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(userRepository.findByEmailIgnoreCase(email)).isPresent();
    }

    private String registrar(String email) {
        Map<String, Object> body = Map.of(
                "email", email,
                "password", "secreto123",
                "nombre", "Usuario Delete",
                "moneda", "PEN",
                "timezone", "America/Lima");
        ResponseEntity<Map> response = restTemplate.postForEntity("/api/auth/register", body, Map.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        return (String) response.getBody().get("token");
    }

    private long crearCategoria(String token) {
        ResponseEntity<Map> response = restTemplate.exchange(
                "/api/categories", HttpMethod.POST,
                conToken(token, Map.of("nombre", "Delete Test", "color", "#6f6a61")),
                Map.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        return ((Number) response.getBody().get("id")).longValue();
    }

    private void crearGasto(String token, long categoriaId) {
        Map<String, Object> body = new HashMap<>();
        body.put("monto", 10);
        body.put("fecha", "2026-11-01");
        body.put("descripcion", "Gasto delete");
        body.put("categoryId", categoriaId);
        ResponseEntity<Map> response = restTemplate.exchange(
                "/api/expenses", HttpMethod.POST, conToken(token, body), Map.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
    }

    private void crearPresupuesto(String token, long categoriaId) {
        ResponseEntity<Map> response = restTemplate.exchange(
                "/api/budgets", HttpMethod.POST,
                conToken(token, Map.of("categoryId", categoriaId, "mes", "2026-11", "monto", 100)),
                Map.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    private void crearRecurrente(String token, long categoriaId) {
        ResponseEntity<Map> response = restTemplate.exchange(
                "/api/recurring-expenses", HttpMethod.POST,
                conToken(token, Map.of(
                        "monto", 10,
                        "fechaInicio", "2026-11-01",
                        "frecuencia", "MONTHLY",
                        "descripcion", "Recurrente delete",
                        "categoryId", categoriaId)),
                Map.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
    }

    private HttpEntity<?> conToken(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new HttpEntity<>(headers);
    }

    private HttpEntity<Map<String, Object>> conToken(String token, Map<String, Object> body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new HttpEntity<>(body, headers);
    }
}
