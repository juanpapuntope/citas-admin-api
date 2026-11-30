package pe.edu.senati.citas_admin_api.usuario.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import pe.edu.senati.citas_admin_api.usuario.dto.UsuarioRequest;
import pe.edu.senati.citas_admin_api.usuario.dto.UsuarioResponse;
import pe.edu.senati.citas_admin_api.usuario.service.UsuarioService;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    // 1. LISTAR USUARIOS
    @GetMapping
    public List<UsuarioResponse> listar(
            @RequestParam(required = false) Long rolId) {

        return usuarioService.listar(rolId);
    }

    // 2. BUSCAR USUARIO POR ID
    @GetMapping("/{id}")
    public UsuarioResponse buscarPorId(@PathVariable Long id) {

        return usuarioService.buscarPorId(id);
    }

    // 3. REGISTRAR USUARIO
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse registrar(
            @Valid @RequestBody UsuarioRequest request) {

        return usuarioService.registrar(request);
    }

    // 4. ACTUALIZAR USUARIO
    @PutMapping("/{id}")
    public UsuarioResponse actualizar(
            @PathVariable Long id,
            @Valid @RequestBody UsuarioRequest request) {

        return usuarioService.actualizar(id, request);
    }

    // 5. ELIMINAR USUARIO
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {

        usuarioService.eliminar(id);
    }
}
