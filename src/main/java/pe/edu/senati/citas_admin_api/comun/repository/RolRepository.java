package pe.edu.senati.citas_admin_api.comun.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import pe.edu.senati.citas_admin_api.comun.entity.Rol;

import java.util.Optional;

@Repository
public interface RolRepository extends JpaRepository<Rol, Long> {

    // Buscar rol por nombre
    Optional<Rol> findByNombre(String nombre);

    // Comprobar si existe un rol
    boolean existsByNombre(String nombre);
}
