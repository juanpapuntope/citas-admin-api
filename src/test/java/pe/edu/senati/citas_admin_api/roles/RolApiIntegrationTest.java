package pe.edu.senati.citas_admin_api.roles;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("demo")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.url=jdbc:h2:mem:roles_test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.jpa.show-sql=false"
})
class RolApiIntegrationTest {

    @Autowired
    private TestRestTemplate rest;

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void iniciarSesionAdmin() {
        rest.getRestTemplate().setInterceptors(List.of());
        ResponseEntity<JsonNode> login = rest.postForEntity("/api/auth/login",
                Map.of("email", "admin@terapias.pe", "password", "Clave123"), JsonNode.class);
        assertThat(login.getStatusCode()).isEqualTo(HttpStatus.OK);
        String token = login.getBody().get("token").asText();
        rest.getRestTemplate().setInterceptors(List.of((request, body, execution) -> {
            request.getHeaders().setBearerAuth(token);
            return execution.execute(request, body);
        }));
    }

    @AfterEach
    void limpiarRolesCreados() {
        jdbc.update("DELETE FROM roles WHERE id > 5");
        rest.getRestTemplate().setInterceptors(List.of());
    }

    @Test
    void listaLosCincoRolesIniciales() {
        ResponseEntity<JsonNode> response = rest.getForEntity("/api/roles", JsonNode.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().size()).isEqualTo(5);
        assertThat(response.getBody().get(0).get("nombre").asText()).isEqualTo("GERENTE");
    }

    @Test
    void devuelveUnRolY404SiNoExiste() {
        ResponseEntity<JsonNode> response = rest.getForEntity("/api/roles/1", JsonNode.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().size()).isEqualTo(2);
        assertThat(response.getBody().get("id").asLong()).isEqualTo(1);
        assertThat(response.getBody().get("nombre").asText()).isEqualTo("GERENTE");

        ResponseEntity<JsonNode> missing = rest.getForEntity("/api/roles/999", JsonNode.class);
        assertThat(missing.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(missing.getBody().get("message").asText()).contains("No existe el rol");
    }

    @Test
    void permiteCrearConsultarRenombrarYEliminarUnRol() {
        ResponseEntity<JsonNode> created = crear("SUPERVISOR");

        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(created.getBody().size()).isEqualTo(2);
        assertThat(created.getBody().get("nombre").asText()).isEqualTo("SUPERVISOR");
        String path = "/api/roles/" + created.getBody().get("id").asLong();
        assertThat(rest.getForEntity(path, JsonNode.class).getBody()).isEqualTo(created.getBody());

        ResponseEntity<JsonNode> updated = actualizar(path, "COORDINADOR");
        assertThat(updated.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(updated.getBody().get("nombre").asText()).isEqualTo("COORDINADOR");
        assertThat(updated.getBody().get("id")).isEqualTo(created.getBody().get("id"));
        assertThat(actualizar(path, "COORDINADOR").getStatusCode()).isEqualTo(HttpStatus.OK);

        ResponseEntity<String> deleted = rest.exchange(path, HttpMethod.DELETE, HttpEntity.EMPTY, String.class);
        assertThat(deleted.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertThat(deleted.getBody()).isNull();
        assertThat(rest.getForEntity(path, JsonNode.class).getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void rechazaNombresRepetidosAlCrearYActualizar() {
        assertThat(crear("GERENTE").getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        ResponseEntity<JsonNode> created = crear("SUPERVISOR");
        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(crear("SUPERVISOR").getStatusCode()).isEqualTo(HttpStatus.CONFLICT);

        String path = "/api/roles/" + created.getBody().get("id").asLong();
        ResponseEntity<JsonNode> duplicate = actualizar(path, "GERENTE");
        assertThat(duplicate.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(duplicate.getBody().get("message").asText()).contains("Ya existe un rol");
        assertThat(rest.getForEntity(path, JsonNode.class).getBody().get("nombre").asText())
                .isEqualTo("SUPERVISOR");
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " ", "ab", "AB", "supervisor", "ROL1", "ROL-ADMIN", "ROL ADMIN",
            "ÁDMIN", "ABCDEFGHIJKLMNOPQRSTU"})
    void rechazaNombreInvalidoAlCrearYActualizar(String nombre) {
        Object request = nombre == null ? Map.of() : Map.of("nombre", nombre);
        assertThat(rest.postForEntity("/api/roles", request, JsonNode.class).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(rest.exchange("/api/roles/1", HttpMethod.PUT, new HttpEntity<>(request), JsonNode.class)
                .getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @ParameterizedTest
    @ValueSource(strings = {"ABC", "ROL_ADMIN", "ABCDEFGHIJKLMNOPQRST"})
    void aceptaLosLimitesDeLongitudYElGuionBajo(String nombre) {
        assertThat(crear(nombre).getStatusCode()).isEqualTo(HttpStatus.CREATED);
    }

    @Test
    void rechazaNombreNullYCuerpoAusente() {
        Map<String, Object> request = new HashMap<>();
        request.put("nombre", null);
        assertThat(rest.postForEntity("/api/roles", request, JsonNode.class).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(rest.postForEntity("/api/roles", HttpEntity.EMPTY, JsonNode.class).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void noEliminaRolesConUsuarios() {
        ResponseEntity<JsonNode> response = rest.exchange("/api/roles/1", HttpMethod.DELETE,
                HttpEntity.EMPTY, JsonNode.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody().get("message").asText()).contains("tiene usuarios");
        assertThat(rest.getForEntity("/api/roles/1", JsonNode.class).getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM usuarios WHERE rol_id = 1", Long.class))
                .isEqualTo(2);
    }

    @Test
    void actualizarOEliminarUnRolInexistenteDevuelve404() {
        assertThat(actualizar("/api/roles/999", "SUPERVISOR").getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(rest.exchange("/api/roles/999", HttpMethod.DELETE, HttpEntity.EMPTY, JsonNode.class)
                .getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    private ResponseEntity<JsonNode> crear(String nombre) {
        return rest.postForEntity("/api/roles", Map.of("nombre", nombre), JsonNode.class);
    }

    private ResponseEntity<JsonNode> actualizar(String path, String nombre) {
        return rest.exchange(path, HttpMethod.PUT, new HttpEntity<>(Map.of("nombre", nombre)), JsonNode.class);
    }
}
