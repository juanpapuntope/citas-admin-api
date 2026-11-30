package pe.edu.senati.citas_admin_api.roles.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RolRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 3, max = 20, message = "El nombre debe tener entre 3 y 20 caracteres")
        @Pattern(regexp = "[A-Z_]+", message = "El nombre solo admite letras MAYÚSCULAS y guion bajo")
        String nombre) {
}
