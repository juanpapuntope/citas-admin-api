package pe.edu.senati.citas_admin_api.auditoria.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record AuditoriaRegistroDTO(
    @NotNull(message = "El usuarioId es obligatorio")
    Long usuarioId,

    @NotBlank(message = "La acción es obligatoria")
    @Pattern(regexp = "(?i)^(LOGIN|CREAR|ACTUALIZAR|ELIMINAR)$", message = "La acción solo puede ser LOGIN, CREAR, ACTUALIZAR o ELIMINAR")
    String accion,

    String tabla,

    Long registroId
) {}
