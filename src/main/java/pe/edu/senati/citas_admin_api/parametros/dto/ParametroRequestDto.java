package pe.edu.senati.citas_admin_api.parametros.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ParametroRequestDto(
    @NotBlank(message = "La clave es obligatoria")
    @Pattern(regexp = "^[A-Z_]+$", message = "La clave debe estar en MAYÚSCULAS y con guion bajo ([A-Z_]+)")
    @Size(max = 40, message = "La clave no puede tener más de 40 caracteres")
    String clave,

    @NotBlank(message = "El valor es obligatorio")
    @Size(max = 100, message = "El valor no puede tener más de 100 caracteres")
    String valor,

    @Size(max = 255, message = "La descripción no puede tener más de 255 caracteres")
    String descripcion
) {}
