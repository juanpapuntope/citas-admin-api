package pe.edu.senati.citas_admin_api.auth.dto;

public record LoginResponseDto(
    Long usuarioId,
    String email,
    String rol,
    String token,
    long expiraEnMinutos
) {}
