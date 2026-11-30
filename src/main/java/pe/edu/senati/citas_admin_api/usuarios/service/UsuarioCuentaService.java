package pe.edu.senati.citas_admin_api.usuarios.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.senati.citas_admin_api.usuarios.dto.ActivoDTO;
import pe.edu.senati.citas_admin_api.usuarios.dto.CambiarPasswordDTO;
import pe.edu.senati.citas_admin_api.usuarios.entity.Usuario;
import pe.edu.senati.citas_admin_api.usuarios.repository.UsuarioRepository;

/** Servicio para activar/desactivar cuentas y cambiar contraseñas de usuarios. */
@Service
@Transactional
public class UsuarioCuentaService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioCuentaService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * Activa o desactiva la cuenta de un usuario.
     * Retorna 204 si tiene éxito, 400 si activo no es válido, 404 si el usuario no existe.
     */
    public void cambiarEstadoActivo(Long id, ActivoDTO dto) {
        if (dto == null || dto.activo() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El campo activo es obligatorio (true o false)");
        }

        Usuario usuario = usuarioRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado con ID: " + id));

        usuario.setActivo(dto.activo());
        usuarioRepository.save(usuario);
    }

    /**
     * Cambia la contraseña de un usuario validando la actual y la longitud de la nueva.
     * Retorna 204 si tiene éxito, 400 si la actual no coincide o la nueva tiene menos de 8 caracteres, 404 si no existe.
     */
    public void cambiarPassword(Long id, CambiarPasswordDTO dto) {
        Usuario usuario = usuarioRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado con ID: " + id));

        if (dto == null || dto.passwordActual() == null || !usuario.getPassword().equals(dto.passwordActual())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contraseña actual no coincide");
        }

        if (dto.passwordNueva() == null || dto.passwordNueva().trim().length() < 8) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La nueva contraseña debe tener al menos 8 caracteres");
        }

        usuario.setPassword(dto.passwordNueva());
        usuarioRepository.save(usuario);
    }
}
