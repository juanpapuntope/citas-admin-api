package pe.edu.senati.citas_admin_api.seguridad;

import com.fasterxml.jackson.databind.JsonNode;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("demo")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.url=jdbc:h2:mem:jwt_test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.jpa.show-sql=false",
        "app.jwt.secreto=clave-jwt-solo-para-las-pruebas-0123456789abcdef",
        "app.jwt.minutos=60"
})
class JwtApiIntegrationTest {

    private static final String SECRETO_PRUEBAS = "clave-jwt-solo-para-las-pruebas-0123456789abcdef";

    @Autowired
    private TestRestTemplate rest;

    @Autowired
    private JwtService jwt;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void loginDevuelveSesionYTokenFirmadoSinContrasena() {
        ResponseEntity<JsonNode> response = login("admin@terapias.pe", "Clave123");
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        JsonNode sesion = response.getBody();
        assertThat(sesion.size()).isEqualTo(5);
        assertThat(sesion.get("usuarioId").asLong()).isEqualTo(3);
        assertThat(sesion.get("email").asText()).isEqualTo("admin@terapias.pe");
        assertThat(sesion.get("rol").asText()).isEqualTo("ADMIN");
        assertThat(sesion.get("expiraEnMinutos").asLong()).isEqualTo(60);
        assertThat(sesion.has("password")).isFalse();

        Claims claims = jwt.validar(sesion.get("token").asText());
        assertThat(claims.getSubject()).isEqualTo("admin@terapias.pe");
        assertThat(claims.get("usuarioId", Long.class)).isEqualTo(3L);
        assertThat(claims.get("rol", String.class)).isEqualTo("ADMIN");
        assertThat(claims).doesNotContainKey("password");
        assertThat(claims.getExpiration().getTime() - claims.getIssuedAt().getTime()).isEqualTo(3_600_000);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM usuarios WHERE LEFT(password, 2) = '$2'", Long.class))
                .isEqualTo(25);
    }

    @ParameterizedTest
    @CsvSource({
            "admin@terapias.pe, Incorrecta123, 401",
            "desconocido@correo.com, Clave123, 401",
            "gerente@terapias.pe, Clave123, 403",
            "ricardo.vilchez@correo.com, Clave123, 403"
    })
    void mantieneLasReglasDeCredencialesActivoYRol(String email, String password, int status) {
        ResponseEntity<JsonNode> response = login(email, password);
        assertThat(response.getStatusCode().value()).isEqualTo(status);
        assertThat(response.getBody().has("token")).isFalse();
    }

    @Test
    void loginValidaLosDatosAunqueSeaUnaRutaPublica() {
        assertThat(rest.postForEntity("/api/auth/login", Map.of(), JsonNode.class).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(login("correo-invalido", "Clave123").getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @ParameterizedTest
    @CsvSource({
            "GET, /api/parametros", "GET, /api/roles", "GET, /api/usuarios", "GET, /api/auditoria",
            "POST, /api/roles", "PUT, /api/roles/1", "DELETE, /api/roles/1",
            "PATCH, /api/usuarios/3/activo"
    })
    void todasLasOperacionesProtegidasExigenToken(String method, String path) {
        ResponseEntity<JsonNode> response = rest.exchange(path, HttpMethod.valueOf(method),
                new HttpEntity<>(Map.of()), JsonNode.class);
        exigirErrorSeguridad(response, 401, "Falta el token o no es válido");
    }

    @ParameterizedTest
    @ValueSource(strings = {"Bearer", "Bearer ", "Bearer no-es-un-token", "Bearer x.y.z"})
    void tokenVacioOMalformadoDevuelve401(String cabecera) {
        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.AUTHORIZATION, cabecera);
        ResponseEntity<JsonNode> response = rest.exchange("/api/parametros", HttpMethod.GET,
                new HttpEntity<>(headers), JsonNode.class);
        exigirErrorSeguridad(response, 401, "Falta el token o no es válido");
    }

    @Test
    void tokenAlteradoDevuelve401() {
        String[] partes = tokenAdmin().split("\\.");
        partes[2] = (partes[2].startsWith("a") ? "b" : "a") + partes[2].substring(1);
        exigirErrorSeguridad(consultar("/api/parametros", String.join(".", partes)), 401,
                "Falta el token o no es válido");
    }

    @Test
    void tokenVencidoDevuelve401() {
        long ahora = System.currentTimeMillis();
        String token = Jwts.builder().subject("admin@terapias.pe")
                .claim("usuarioId", 3L).claim("rol", "ADMIN")
                .issuedAt(new Date(ahora - 120_000)).expiration(new Date(ahora - 60_000))
                .signWith(Keys.hmacShaKeyFor(SECRETO_PRUEBAS.getBytes(StandardCharsets.UTF_8)), Jwts.SIG.HS256)
                .compact();
        exigirErrorSeguridad(consultar("/api/parametros", token), 401, "Falta el token o no es válido");
    }

    @Test
    void tokenDeOtraClaveDevuelve401() {
        JwtService otraApi = new JwtService("otra-api-con-una-clave-distinta-de-al-menos-32-bytes", 60);
        String token = otraApi.generar("admin@terapias.pe", Map.of("usuarioId", 3L, "rol", "ADMIN"));
        exigirErrorSeguridad(consultar("/api/parametros", token), 401, "Falta el token o no es válido");
    }

    @Test
    void tokenSinIdentidadCompletaOSinVencimientoDevuelve401() {
        String sinUsuario = jwt.generar("admin@terapias.pe", Map.of("rol", "ADMIN"));
        exigirErrorSeguridad(consultar("/api/parametros", sinUsuario), 401, "Falta el token o no es válido");
        String sinVencimiento = Jwts.builder().subject("admin@terapias.pe")
                .claim("usuarioId", 3L).claim("rol", "ADMIN")
                .signWith(Keys.hmacShaKeyFor(SECRETO_PRUEBAS.getBytes(StandardCharsets.UTF_8)), Jwts.SIG.HS256)
                .compact();
        exigirErrorSeguridad(consultar("/api/parametros", sinVencimiento), 401, "Falta el token o no es válido");
    }

    @Test
    void tokenDeOtroRolDevuelve403EnJson() {
        String token = jwt.generar("ana.quispe@correo.com", Map.of("usuarioId", 13L, "rol", "CLIENTE"));
        exigirErrorSeguridad(consultar("/api/parametros", token), 403, "Tu rol no puede usar este recurso");
    }

    @Test
    void basicAuthYaNoPermiteEntrar() {
        HttpHeaders headers = new HttpHeaders();
        headers.setBasicAuth("admin@terapias.pe", "Clave123");
        ResponseEntity<JsonNode> response = rest.exchange("/api/parametros", HttpMethod.GET,
                new HttpEntity<>(headers), JsonNode.class);
        exigirErrorSeguridad(response, 401, "Falta el token o no es válido");
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/parametros", "/api/roles", "/api/usuarios", "/api/auditoria"})
    void tokenAdminPermiteConsultarLosModulos(String path) {
        assertThat(consultar(path, tokenAdmin()).getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void cadaPeticionNecesitaSuTokenYNoSeCreanSesiones() {
        ResponseEntity<JsonNode> response = consultar("/api/roles", tokenAdmin());
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getHeaders().get(HttpHeaders.SET_COOKIE)).isNull();
        exigirErrorSeguridad(rest.getForEntity("/api/roles", JsonNode.class), 401, "Falta el token o no es válido");
    }

    @Test
    void losErroresDeNegocioConTokenConservan400404Y409() {
        String token = tokenAdmin();
        assertThat(consultar("/api/parametros/999", token).getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        ResponseEntity<JsonNode> invalid = rest.exchange("/api/roles", HttpMethod.POST,
                new HttpEntity<>(Map.of("nombre", "ab"), headers), JsonNode.class);
        assertThat(invalid.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        ResponseEntity<JsonNode> inUse = rest.exchange("/api/roles/1", HttpMethod.DELETE,
                new HttpEntity<>(headers), JsonNode.class);
        assertThat(inUse.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(inUse.getBody().get("message").asText()).contains("tiene usuarios");
    }

    @Test
    void inicioYLoginSiguenSiendoPublicos() {
        assertThat(rest.getForEntity("/", JsonNode.class).getStatusCode()).isEqualTo(HttpStatus.OK);
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth("token-invalido");
        ResponseEntity<JsonNode> response = rest.exchange("/api/auth/login", HttpMethod.POST,
                new HttpEntity<>(Map.of("email", "admin@terapias.pe", "password", "Clave123"), headers),
                JsonNode.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void corsPermiteElOrigenConfiguradoYRechazaOtros() {
        HttpHeaders headers = new HttpHeaders();
        headers.setOrigin("http://localhost:5173");
        headers.setAccessControlRequestMethod(HttpMethod.GET);
        ResponseEntity<String> allowed = rest.exchange("/api/parametros", HttpMethod.OPTIONS,
                new HttpEntity<>(headers), String.class);
        assertThat(allowed.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(allowed.getHeaders().getAccessControlAllowOrigin()).isEqualTo("http://localhost:5173");

        headers.setOrigin("http://sitio-malo.com");
        assertThat(rest.exchange("/api/parametros", HttpMethod.OPTIONS, new HttpEntity<>(headers), String.class)
                .getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    private ResponseEntity<JsonNode> login(String email, String password) {
        return rest.postForEntity("/api/auth/login", Map.of("email", email, "password", password), JsonNode.class);
    }

    private String tokenAdmin() {
        ResponseEntity<JsonNode> response = login("admin@terapias.pe", "Clave123");
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        return response.getBody().get("token").asText();
    }

    private ResponseEntity<JsonNode> consultar(String path, String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        return rest.exchange(path, HttpMethod.GET, new HttpEntity<>(headers), JsonNode.class);
    }

    private void exigirErrorSeguridad(ResponseEntity<JsonNode> response, int status, String mensaje) {
        assertThat(response.getStatusCode().value()).isEqualTo(status);
        assertThat(response.getBody().get("status").asInt()).isEqualTo(status);
        assertThat(response.getBody().get("message").asText()).contains(mensaje);
    }
}
