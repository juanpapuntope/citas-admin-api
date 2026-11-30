package pe.edu.senati.citas_admin_api.auditoria.repository;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import pe.edu.senati.citas_admin_api.auditoria.entity.Auditoria;

public interface AuditoriaRepository extends JpaRepository<Auditoria, Long>, JpaSpecificationExecutor<Auditoria> {

    List<Auditoria> findAllByOrderByFechaDescIdDesc();

    List<Auditoria> findByUsuarioIdOrderByFechaDescIdDesc(Long usuarioId);

    List<Auditoria> findByFechaBetweenOrderByFechaDescIdDesc(LocalDateTime desde, LocalDateTime hasta);
}
