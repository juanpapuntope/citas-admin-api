package pe.edu.senati.citas_admin_api.usuarios.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import pe.edu.senati.citas_admin_api.usuarios.dto.ActivoDTO;
import pe.edu.senati.citas_admin_api.usuarios.dto.CambiarPasswordDTO;
import pe.edu.senati.citas_admin_api.usuarios.service.UsuarioCuentaService;

/**
 * Web services REST para gestión de cuentas de usuario:
 * PATCH /api/usuarios/{id}/activo
 * PATCH /api/usuarios/{id}/password
 */
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioCuentaController {

    private final UsuarioCuentaService service;

    public UsuarioCuentaController(UsuarioCuentaService service) {
        this.service = service;
    }

    /**
     * PATCH /api/usuarios/{id}/activo
     * Envía: activo (true o false).
     * Devuelve: nada (204 No Content).
     * Errores: 400 (activo inválido o nulo), 404 (usuario no existe).
     */
    @PatchMapping("/{id}/activo")
    public ResponseEntity<Void> cambiarEstadoActivo(
            @PathVariable Long id,
            @Valid @RequestBody ActivoDTO dto) {
        service.cambiarEstadoActivo(id, dto);
        return ResponseEntity.noContent().build();
    }

    /**
     * PATCH /api/usuarios/{id}/password
     * Envía: passwordActual, passwordNueva.
     * Devuelve: nada (204 No Content).
     * Errores: 400 (contraseña actual incorrecta o nueva < 8 caracteres), 404 (usuario no existe).
     */
    @PatchMapping("/{id}/password")
    public ResponseEntity<Void> cambiarPassword(
            @PathVariable Long id,
            @Valid @RequestBody CambiarPasswordDTO dto) {
        service.cambiarPassword(id, dto);
        return ResponseEntity.noContent().build();
    }
}
