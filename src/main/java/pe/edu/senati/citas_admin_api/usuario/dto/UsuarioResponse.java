package pe.edu.senati.citas_admin_api.usuario.dto;

import java.time.LocalDateTime;

public class UsuarioResponse {

    private Long id;
    private String email;
    private Long rolId;
    private String rol;
    private Boolean activo;
    private LocalDateTime creadoEn;

    public UsuarioResponse() {
    }

    public UsuarioResponse(Long id, String email, Long rolId,
                           String rol, Boolean activo,
                           LocalDateTime creadoEn) {
        this.id = id;
        this.email = email;
        this.rolId = rolId;
        this.rol = rol;
        this.activo = activo;
        this.creadoEn = creadoEn;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Long getRolId() {
        return rolId;
    }

    public void setRolId(Long rolId) {
        this.rolId = rolId;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }

    public LocalDateTime getCreadoEn() {
        return creadoEn;
    }

    public void setCreadoEn(LocalDateTime creadoEn) {
        this.creadoEn = creadoEn;
    }
}
