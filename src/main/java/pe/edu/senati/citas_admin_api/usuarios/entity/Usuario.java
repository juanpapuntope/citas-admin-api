package pe.edu.senati.citas_admin_api.usuarios.entity;

import java.time.LocalDateTime;
import jakarta.persistence.*;
import pe.edu.senati.citas_admin_api.roles.entity.Rol;

/** Cada objeto es una fila de la tabla "usuarios" (las cuentas para iniciar sesión). */
@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    // Contraseña en texto plano SOLO para aprender (la próxima clase se cifra)
    @Column(nullable = false, length = 60)
    private String password;

    @Column(name = "rol_id", nullable = false)
    private Long rolId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rol_id", insertable = false, updatable = false)
    private Rol rol;

    @Column(nullable = false)
    private Boolean activo = true;

    @Column(name = "creado_en", nullable = false)
    private LocalDateTime creadoEn;

    public Usuario() {
    }

    public Usuario(Long id, String email, String password, Long rolId, Boolean activo, LocalDateTime creadoEn) {
        this.id = id;
        this.email = email;
        this.password = password;
        this.rolId = rolId;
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

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Long getRolId() {
        return rolId;
    }

    public void setRolId(Long rolId) {
        this.rolId = rolId;
    }

    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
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
