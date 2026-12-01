package pe.edu.senati.citas_admin_api.seguridad;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/** Crea y valida tokens firmados con HMAC-SHA256. */
@Service
public class JwtService {

    private final SecretKey clave;
    private final long minutos;

    public JwtService(@Value("${app.jwt.secreto}") String secreto,
                      @Value("${app.jwt.minutos}") long minutos) {
        this.clave = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
        if (minutos <= 0) {
            throw new IllegalArgumentException("La duración del token debe ser mayor que cero");
        }
        this.minutos = minutos;
    }

    public String generar(String sujeto, Map<String, Object> datos) {
        Date ahora = new Date();
        return Jwts.builder()
                .claims(datos)
                .subject(sujeto)
                .issuedAt(ahora)
                .expiration(new Date(ahora.getTime() + minutos * 60_000))
                .signWith(clave, Jwts.SIG.HS256)
                .compact();
    }

    /** Rechaza firmas inválidas y tokens vencidos mediante JwtException. */
    public Claims validar(String token) {
        return Jwts.parser().verifyWith(clave).build().parseSignedClaims(token).getPayload();
    }

    public long getMinutos() {
        return minutos;
    }
}
