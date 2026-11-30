package pe.edu.senati.citas_admin_api.parametros.dto;

public record ParametroResponseDto(
    Long id,
    String clave,
    String valor,
    String descripcion
) {}
