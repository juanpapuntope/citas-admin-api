package pe.edu.senati.citas_admin_api.seguridad;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;

import io.jsonwebtoken.Claims;

public final class SesionActual {

    private SesionActual() {
    }

    private static Claims datos() {

        Authentication a = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (a == null || !(a.getDetails() instanceof Claims datos)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "No hay una sesión válida"
            );
        }

        return datos;
    }

    public static Long usuarioId() {
        return datos().get("usuarioId", Long.class);
    }

    public static String rol() {
        return datos().get("rol", String.class);
    }

    public static Long id(String nombre) {
        return datos().get(nombre, Long.class);
    }

    public static void exigirPropio(String nombre, Long idDeLaRuta) {

        if (idDeLaRuta == null || !idDeLaRuta.equals(id(nombre))) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Solo puedes ver o cambiar tus propios datos"
            );
        }
    }
}
