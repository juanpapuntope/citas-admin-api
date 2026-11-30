package pe.edu.senati.citas_admin_api.roles.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.senati.citas_admin_api.roles.entity.Rol;

public interface RolRepository extends JpaRepository<Rol, Long> {
}
