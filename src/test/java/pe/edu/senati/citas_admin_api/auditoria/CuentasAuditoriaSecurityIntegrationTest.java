package pe.edu.senati.citas_admin_api.auditoria;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import pe.edu.senati.citas_admin_api.seguridad.JwtService;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("demo")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.url=jdbc:h2:mem:cuentas_auditoria_test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.jpa.show-sql=false",
        "app.jwt.secreto=clave-jwt-solo-para-las-pruebas-0123456789abcdef",
        "app.jwt.minutos=60",
        "app.cors.origenes=http://localhost:5173,http://localhost:8081"
})
class CuentasAuditoriaSecurityIntegrationTest {

    @Autowired
    private TestRestTemplate rest;

    @Autowired
    private JwtService jwt;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private PasswordEncoder encoder;

    @Test
    void cambiarEstadoActivoRespetaReglasDeNegocioYOwasp() {
        String token = tokenAdmin();

        ResponseEntity<JsonNode> activar22 = enviarPatch("/api/usuarios/22/activo", Map.of("activo", true), token);
        assertThat(activar22.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

        ResponseEntity<JsonNode> inexistente = enviarPatch("/api/usuarios/999/activo", Map.of("activo", false), token);
        assertThat(inexistente.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);

        ResponseEntity<JsonNode> propiaCuenta = enviarPatch("/api/usuarios/3/activo", Map.of("activo", false), token);
        assertThat(propiaCuenta.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(propiaCuenta.getBody().get("message").asText()).contains("propia cuenta");

        ResponseEntity<JsonNode> sinCampo = enviarPatch("/api/usuarios/22/activo", Map.of(), token);
        assertThat(sinCampo.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void cambiarPasswordValidaConBCryptYCifraLaNuevaClave() {
        String token = tokenAdmin();

        ResponseEntity<JsonNode> cambioOk = enviarPatch("/api/usuarios/13/password",
                Map.of("passwordActual", "Clave123", "passwordNueva", "NuevaClave456"), token);
        assertThat(cambioOk.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

        String hashActual = jdbc.queryForObject("SELECT password FROM usuarios WHERE id = 13", String.class);
        assertThat(hashActual).startsWith("$2");
        assertThat(encoder.matches("NuevaClave456", hashActual)).isTrue();

        ResponseEntity<JsonNode> actualIncorrecta = enviarPatch("/api/usuarios/13/password",
                Map.of("passwordActual", "Clave123", "passwordNueva", "OtraClave789"), token);
        assertThat(actualIncorrecta.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);

        ResponseEntity<JsonNode> muyCorta = enviarPatch("/api/usuarios/13/password",
                Map.of("passwordActual", "NuevaClave456", "passwordNueva", "123"), token);
        assertThat(muyCorta.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);

        ResponseEntity<JsonNode> restaurar = enviarPatch("/api/usuarios/13/password",
                Map.of("passwordActual", "NuevaClave456", "passwordNueva", "Clave123"), token);
        assertThat(restaurar.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }

    @Test
    void auditoriaConsultaYRegistraTomandoUsuarioDelToken() {
        String token = tokenAdmin();

        ResponseEntity<JsonNode> listaCompleta = consultar("/api/auditoria", token);
        assertThat(listaCompleta.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(listaCompleta.getBody().size()).isGreaterThanOrEqualTo(13);

        ResponseEntity<JsonNode> porUsuario3 = consultar("/api/auditoria?usuarioId=3", token);
        assertThat(porUsuario3.getStatusCode()).isEqualTo(HttpStatus.OK);
        for (JsonNode item : porUsuario3.getBody()) {
            assertThat(item.get("usuarioId").asLong()).isEqualTo(3L);
        }

        ResponseEntity<JsonNode> creado = enviarPost("/api/auditoria",
                Map.of("accion", "CREAR", "tabla", "servicios", "registroId", 10), token);
        assertThat(creado.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(creado.getBody().get("usuarioId").asLong()).isEqualTo(3L);
        assertThat(creado.getBody().get("accion").asText()).isEqualTo("CREAR");

        ResponseEntity<JsonNode> intentoSpoofing = enviarPost("/api/auditoria",
                Map.of("usuarioId", 15, "accion", "ACTUALIZAR", "tabla", "roles", "registroId", 2), token);
        assertThat(intentoSpoofing.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(intentoSpoofing.getBody().get("usuarioId").asLong()).isEqualTo(3L);

        ResponseEntity<JsonNode> accionInvalida = enviarPost("/api/auditoria",
                Map.of("accion", "BORRAR", "tabla", "servicios", "registroId", 10), token);
        assertThat(accionInvalida.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void corsPermiteOrigenesConfiguradosYRechazaNoAutorizados() {
        HttpHeaders headers5173 = new HttpHeaders();
        headers5173.setOrigin("http://localhost:5173");
        headers5173.setAccessControlRequestMethod(HttpMethod.GET);
        ResponseEntity<String> ok5173 = rest.exchange("/api/auditoria", HttpMethod.OPTIONS,
                new HttpEntity<>(headers5173), String.class);
        assertThat(ok5173.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(ok5173.getHeaders().getAccessControlAllowOrigin()).isEqualTo("http://localhost:5173");

        HttpHeaders headers8081 = new HttpHeaders();
        headers8081.setOrigin("http://localhost:8081");
        headers8081.setAccessControlRequestMethod(HttpMethod.PATCH);
        ResponseEntity<String> ok8081 = rest.exchange("/api/usuarios/22/activo", HttpMethod.OPTIONS,
                new HttpEntity<>(headers8081), String.class);
        assertThat(ok8081.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(ok8081.getHeaders().getAccessControlAllowOrigin()).isEqualTo("http://localhost:8081");

        HttpHeaders headersMalo = new HttpHeaders();
        headersMalo.setOrigin("http://sitio-malo.com");
        headersMalo.setAccessControlRequestMethod(HttpMethod.GET);
        ResponseEntity<String> rechazado = rest.exchange("/api/auditoria", HttpMethod.OPTIONS,
                new HttpEntity<>(headersMalo), String.class);
        assertThat(rechazado.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void rutasDeCuentasYAuditoriaExigenTokenYRolAdmin() {
        assertThat(rest.getForEntity("/api/auditoria", JsonNode.class).getStatusCode())
                .isEqualTo(HttpStatus.UNAUTHORIZED);

        String tokenCliente = jwt.generar("ana.quispe@correo.com", Map.of("usuarioId", 13L, "rol", "CLIENTE"));
        assertThat(consultar("/api/auditoria", tokenCliente).getStatusCode())
                .isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(enviarPatch("/api/usuarios/22/activo", Map.of("activo", true), tokenCliente).getStatusCode())
                .isEqualTo(HttpStatus.FORBIDDEN);
    }

    private String tokenAdmin() {
        ResponseEntity<JsonNode> response = rest.postForEntity("/api/auth/login",
                Map.of("email", "admin@terapias.pe", "password", "Clave123"), JsonNode.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        return response.getBody().get("token").asText();
    }

    private ResponseEntity<JsonNode> consultar(String path, String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        return rest.exchange(path, HttpMethod.GET, new HttpEntity<>(headers), JsonNode.class);
    }

    private ResponseEntity<JsonNode> enviarPost(String path, Map<String, Object> body, String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return rest.exchange(path, HttpMethod.POST, new HttpEntity<>(body, headers), JsonNode.class);
    }

    private ResponseEntity<JsonNode> enviarPatch(String path, Map<String, Object> body, String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return rest.exchange(path, HttpMethod.PATCH, new HttpEntity<>(body, headers), JsonNode.class);
    }
}
