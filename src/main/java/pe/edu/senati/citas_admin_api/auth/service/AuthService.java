package pe.edu.senati.citas_admin_api.auth.service;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.senati.citas_admin_api.auth.dto.LoginRequestDto;
import pe.edu.senati.citas_admin_api.auth.dto.LoginResponseDto;
import pe.edu.senati.citas_admin_api.seguridad.JwtService;
import pe.edu.senati.citas_admin_api.usuarios.entity.Usuario;
import pe.edu.senati.citas_admin_api.usuarios.repository.UsuarioRepository;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder encoder, JwtService jwt) {
        this.usuarioRepository = usuarioRepository;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    public LoginResponseDto login(LoginRequestDto request) {
        Usuario usuario = usuarioRepository.findByEmail(request.email())
                .filter(x -> encoder.matches(request.password(), x.getPassword()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos"));

        // Revisar que esté activo
        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "El usuario está inactivo");
        }

        // Revisar que su rol sea ADMIN
        String rol = usuario.getRol() != null ? usuario.getRol().getNombre() : "";
        if (!"ADMIN".equals(rol)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo el Admin puede usar esta API (rol: " + rol + ")");
        }

        String token = jwt.generar(usuario.getEmail(), Map.of("usuarioId", usuario.getId(), "rol", rol));
        return new LoginResponseDto(usuario.getId(), usuario.getEmail(), rol, token, jwt.getMinutos());
    }
}
