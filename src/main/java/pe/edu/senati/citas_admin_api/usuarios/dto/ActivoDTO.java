package pe.edu.senati.citas_admin_api.usuarios.dto;

import jakarta.validation.constraints.NotNull;

public record ActivoDTO(
    @NotNull(message = "El campo activo es obligatorio")
    Boolean activo
) {}
