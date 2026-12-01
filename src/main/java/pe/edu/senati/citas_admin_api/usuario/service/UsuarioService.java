package pe.edu.senati.citas_admin_api.usuario.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import pe.edu.senati.citas_admin_api.usuarios.entity.Usuario;
import pe.edu.senati.citas_admin_api.roles.entity.Rol;
import pe.edu.senati.citas_admin_api.usuarios.repository.UsuarioRepository;
import pe.edu.senati.citas_admin_api.roles.repository.RolRepository;
import pe.edu.senati.citas_admin_api.usuario.dto.UsuarioRequest;
import pe.edu.senati.citas_admin_api.usuario.dto.UsuarioResponse;

@Service
@Transactional
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final JdbcTemplate jdbcTemplate;
    private final PasswordEncoder encoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            JdbcTemplate jdbcTemplate,
            PasswordEncoder encoder) {

        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.jdbcTemplate = jdbcTemplate;
        this.encoder = encoder;
    }

    // 1. LISTAR USUARIOS
    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar(Long rolId) {

        List<Usuario> usuarios;

        if (rolId != null) {
            usuarios = usuarioRepository.findByRol_Id(rolId);
        } else {
            usuarios = usuarioRepository.findAll();
        }

        return usuarios.stream()
                .map(this::convertirResponse)
                .toList();
    }

    // 2. BUSCAR USUARIO POR ID
    @Transactional(readOnly = true)
    public UsuarioResponse buscarPorId(Long id) {

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No existe el usuario con ID: " + id
                ));

        return convertirResponse(usuario);
    }

    // 3. REGISTRAR USUARIO
    public UsuarioResponse registrar(UsuarioRequest request) {

        if (request == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Los datos del usuario son obligatorios"
            );
        }

        if (!StringUtils.hasText(request.getPassword())
                || request.getPassword().length() < 8) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La contraseña debe tener al menos 8 caracteres"
            );
        }

        verificarCorreoDisponible(request.getEmail(), null);

        Rol rol = buscarRol(request.getRolId());

        Usuario usuario = new Usuario();

        usuario.setEmail(request.getEmail());

        // Cifrar contraseña utilizando BCrypt
        usuario.setPassword(encoder.encode(request.getPassword()));

        usuario.setRol(rol);

        usuario.setActivo(
                request.getActivo() != null
                        ? request.getActivo()
                        : true
        );

        usuario.setCreadoEn(LocalDateTime.now());

        Usuario guardado = usuarioRepository.save(usuario);

        return convertirResponse(guardado);
    }

    // 4. ACTUALIZAR USUARIO
    public UsuarioResponse actualizar(Long id, UsuarioRequest request) {

        if (request == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Los datos del usuario son obligatorios"
            );
        }

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No existe el usuario con ID: " + id
                ));

        verificarCorreoDisponible(request.getEmail(), id);

        Rol rol = buscarRol(request.getRolId());

        usuario.setEmail(request.getEmail());
        usuario.setRol(rol);

        // Si no envían contraseña, se conserva la anterior.
        if (StringUtils.hasText(request.getPassword())) {

            if (request.getPassword().length() < 8) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "La contraseña debe tener al menos 8 caracteres"
                );
            }

            // Cifrar la nueva contraseña con BCrypt
            usuario.setPassword(
                    encoder.encode(request.getPassword())
            );
        }

        if (request.getActivo() != null) {
            usuario.setActivo(request.getActivo());
        }

        Usuario actualizado = usuarioRepository.save(usuario);

        return convertirResponse(actualizado);
    }

    // 5. ELIMINAR USUARIO
    public void eliminar(Long id) {

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No existe el usuario con ID: " + id
                ));

        // Comprobar si tiene perfiles o registros de auditoría.
        if (tieneRegistrosRelacionados(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No se puede eliminar el usuario porque tiene perfiles o auditoría"
            );
        }

        try {
            usuarioRepository.delete(usuario);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No se puede eliminar el usuario porque está relacionado con otros registros"
            );
        }
    }

    // MÉTODOS AUXILIARES

    private Rol buscarRol(Long rolId) {

        if (rolId == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El rol es obligatorio"
            );
        }

        return rolRepository.findById(rolId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "El rol indicado no existe"
                ));
    }

    private void verificarCorreoDisponible(
            String email,
            Long idActual) {

        if (!StringUtils.hasText(email)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El correo es obligatorio"
            );
        }

        usuarioRepository.findByEmail(email).ifPresent(usuario -> {

            if (idActual == null
                    || !usuario.getId().equals(idActual)) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "El correo ya está registrado"
                );
            }
        });
    }

    private boolean tieneRegistrosRelacionados(Long usuarioId) {

        String[] tablas = {
            "terapistas",
            "clientes",
            "recepcionistas",
            "auditoria"
        };

        for (String tabla : tablas) {

            Integer cantidad = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM " + tabla
                            + " WHERE usuario_id = ?",
                    Integer.class,
                    usuarioId
            );

            if (cantidad != null && cantidad > 0) {
                return true;
            }
        }

        return false;
    }

    private UsuarioResponse convertirResponse(Usuario usuario) {

        return new UsuarioResponse(
                usuario.getId(),
                usuario.getEmail(),
                usuario.getRol().getId(),
                usuario.getRol().getNombre(),
                usuario.getActivo(),
                usuario.getCreadoEn()
        );
    }
}
