package GeoGasto;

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
class DateValidationApiIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void gastoRechazaFechaAnteriorAl2000() {
        String token = registrar("fecha-gasto-" + UUID.randomUUID() + "@test.com");
        long categoriaId = crearCategoria(token);

        Map<String, Object> body = new HashMap<>();
        body.put("monto", 10);
        body.put("fecha", "1999-12-31");
        body.put("descripcion", "Fecha antigua");
        body.put("categoryId", categoriaId);

        ResponseEntity<Map> response = restTemplate.exchange(
                "/api/expenses", HttpMethod.POST, conToken(token, body), Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().get("message")).asString()
                .contains("anterior al 1 de enero de 2000");
    }

    @Test
    void ingresoRechazaFechaAnteriorAl2000() {
        String token = registrar("fecha-ingreso-" + UUID.randomUUID() + "@test.com");

        Map<String, Object> body = new HashMap<>();
        body.put("monto", 10);
        body.put("fecha", "1999-12-31");
        body.put("descripcion", "Fecha antigua");
        body.put("fuente", "Prueba");

        ResponseEntity<Map> response = restTemplate.exchange(
                "/api/incomes", HttpMethod.POST, conToken(token, body), Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().get("message")).asString()
                .contains("anterior al 1 de enero de 2000");
    }

    @Test
    void recurrenteRechazaFechaAnteriorAl2000() {
        String token = registrar("fecha-recurrente-" + UUID.randomUUID() + "@test.com");

        Map<String, Object> body = new HashMap<>();
        body.put("monto", 10);
        body.put("fechaInicio", "1999-12-31");
        body.put("frecuencia", "MONTHLY");
        body.put("descripcion", "Fecha antigua");

        ResponseEntity<Map> response = restTemplate.exchange(
                "/api/recurring-expenses", HttpMethod.POST, conToken(token, body), Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().get("message")).asString()
                .contains("anterior al 1 de enero de 2000");
    }

    @Test
    void gastoAceptaFechaDel2000() {
        String token = registrar("fecha-2000-" + UUID.randomUUID() + "@test.com");
        long categoriaId = crearCategoria(token);

        Map<String, Object> body = new HashMap<>();
        body.put("monto", 10);
        body.put("fecha", "2000-01-01");
        body.put("descripcion", "Primer día permitido");
        body.put("categoryId", categoriaId);

        ResponseEntity<Map> response = restTemplate.exchange(
                "/api/expenses", HttpMethod.POST, conToken(token, body), Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
    }

    private String registrar(String email) {
        Map<String, Object> body = Map.of(
                "email", email,
                "password", "secreto123",
                "nombre", "Usuario Fechas",
                "moneda", "PEN",
                "timezone", "America/Lima");

        ResponseEntity<Map> response = restTemplate.postForEntity("/api/auth/register", body, Map.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        return (String) response.getBody().get("token");
    }

    private long crearCategoria(String token) {
        Map<String, Object> body = Map.of("nombre", "Fechas Test", "color", "#6f6a61");
        ResponseEntity<Map> response = restTemplate.exchange(
                "/api/categories", HttpMethod.POST, conToken(token, body), Map.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        return ((Number) response.getBody().get("id")).longValue();
    }

    private HttpEntity<Map<String, Object>> conToken(String token, Map<String, Object> body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new HttpEntity<>(body, headers);
    }
}
