package pe.edu.senati.citas_admin_api.auditoria.dto;

import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonFormat;

public record AuditoriaDTO(
    Long id,
    Long usuarioId,
    String accion,
    String tabla,
    Long registroId,
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    LocalDateTime fecha
) {}
