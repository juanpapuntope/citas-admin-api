package pe.edu.senati.citas_admin_api.seguridad;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.MalformedJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/** Autentica cada petición con los datos de un token Bearer válido. */
@Component
public class JwtFiltro extends OncePerRequestFilter {

    private final JwtService jwt;

    public JwtFiltro(JwtService jwt) {
        this.jwt = jwt;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String cabecera = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (cabecera != null && cabecera.startsWith("Bearer ")) {
            try {
                Claims datos = jwt.validar(cabecera.substring(7).trim());
                String rol = datos.get("rol", String.class);
                Long usuarioId = datos.get("usuarioId", Long.class);
                if (datos.getSubject() == null || datos.getSubject().isBlank()
                        || rol == null || !rol.matches("[A-Z_]{3,20}")
                        || usuarioId == null || usuarioId <= 0 || datos.getExpiration() == null) {
                    throw new MalformedJwtException("El token no contiene una sesión válida");
                }
                var autenticacion = new UsernamePasswordAuthenticationToken(
                        datos.getSubject(), null, List.of(new SimpleGrantedAuthority("ROLE_" + rol)));
                // El paso 4 leerá estos claims mediante SesionActual.
                autenticacion.setDetails(datos);
                var contexto = SecurityContextHolder.createEmptyContext();
                contexto.setAuthentication(autenticacion);
                SecurityContextHolder.setContext(contexto);
            } catch (JwtException | IllegalArgumentException exception) {
                SecurityContextHolder.clearContext();
            }
        }
        chain.doFilter(request, response);
    }
}
