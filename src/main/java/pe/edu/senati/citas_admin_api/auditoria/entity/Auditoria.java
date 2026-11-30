package pe.edu.senati.citas_admin_api.auditoria.entity;

import java.time.LocalDateTime;
import jakarta.persistence.*;

/** Cada objeto es una fila de la tabla "auditoria" (registro de quién hizo qué). */
@Entity
@Table(name = "auditoria")
public class Auditoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @Column(nullable = false, length = 20)
    private String accion;

    @Column(length = 40)
    private String tabla;

    @Column(name = "registro_id")
    private Long registroId;

    @Column(nullable = false)
    private LocalDateTime fecha;

    public Auditoria() {
    }

    public Auditoria(Long id, Long usuarioId, String accion, String tabla, Long registroId, LocalDateTime fecha) {
        this.id = id;
        this.usuarioId = usuarioId;
        this.accion = accion;
        this.tabla = tabla;
        this.registroId = registroId;
        this.fecha = fecha;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public String getAccion() {
        return accion;
    }

    public void setAccion(String accion) {
        this.accion = accion;
    }

    public String getTabla() {
        return tabla;
    }

    public void setTabla(String tabla) {
        this.tabla = tabla;
    }

    public Long getRegistroId() {
        return registroId;
    }

    public void setRegistroId(Long registroId) {
        this.registroId = registroId;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }
}
