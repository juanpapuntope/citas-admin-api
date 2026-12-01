package pe.edu.senati.citas_admin_api.auth.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.senati.citas_admin_api.auth.dto.LoginRequestDto;
import pe.edu.senati.citas_admin_api.auth.dto.LoginResponseDto;
import pe.edu.senati.citas_admin_api.usuarios.entity.Usuario;
import pe.edu.senati.citas_admin_api.usuarios.repository.UsuarioRepository;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder encoder;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder encoder) {
        this.usuarioRepository = usuarioRepository;
        this.encoder = encoder;
    }

    public LoginResponseDto login(LoginRequestDto request) {
        Usuario usuario = usuarioRepository.findByEmail(request.email())
                .filter(x -> encoder.matches(request.password(), x.getPassword()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos"));

        // Revisar que esté activo
        if (Boolean.FALSE.equals(usuario.getActivo())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "El usuario está inactivo");
        }

        // Revisar que su rol sea ADMIN
        String rol = usuario.getRol() != null ? usuario.getRol().getNombre() : "";
        if (!"ADMIN".equalsIgnoreCase(rol)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo el Admin puede usar esta API (rol: " + rol + ")");
        }

        return new LoginResponseDto(usuario.getId(), usuario.getEmail(), rol);
    }
}
