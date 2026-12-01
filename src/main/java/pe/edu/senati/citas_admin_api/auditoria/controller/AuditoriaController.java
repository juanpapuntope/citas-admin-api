package pe.edu.senati.citas_admin_api.auditoria.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import pe.edu.senati.citas_admin_api.auditoria.dto.AuditoriaDTO;
import pe.edu.senati.citas_admin_api.auditoria.dto.AuditoriaRegistroDTO;
import pe.edu.senati.citas_admin_api.auditoria.service.AuditoriaService;

/**
 * Web services REST para auditoría.
 *
 * GET  /api/auditoria
 * POST /api/auditoria
 *
 * El usuario que realiza la acción se identifica mediante
 * el token JWT y no mediante el Body.
 */
@RestController
@RequestMapping("/api/auditoria")
public class AuditoriaController {

    private final AuditoriaService service;

    public AuditoriaController(AuditoriaService service) {
        this.service = service;
    }

    /**
     * GET /api/auditoria?usuarioId=3&desde=2026-11-01&hasta=2026-11-30
     *
     * Filtros opcionales:
     * usuarioId, desde y hasta.
     *
     * Devuelve los registros más recientes primero.
     */
    @GetMapping
    public List<AuditoriaDTO> listar(

            @RequestParam(required = false) Long usuarioId,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate desde,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate hasta) {

        return service.listar(usuarioId, desde, hasta);
    }

    /**
     * POST /api/auditoria
     *
     * Recibe:
     * accion, tabla y registroId.
     *
     * El usuarioId se obtiene automáticamente del token JWT.
     *
     * Devuelve:
     * 201 Created.
     */
    @PostMapping
    public ResponseEntity<AuditoriaDTO> registrar(
            @Valid @RequestBody AuditoriaRegistroDTO dto) {

        AuditoriaDTO creado = service.registrar(dto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(creado);
    }
}
