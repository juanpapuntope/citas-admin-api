package pe.edu.senati.citas_admin_api.comun.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import pe.edu.senati.citas_admin_api.comun.entity.Usuario;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // Buscar usuario por correo
    Optional<Usuario> findByEmail(String email);

    // Comprobar si el correo ya existe
    boolean existsByEmail(String email);

    // Listar usuarios por rol
    List<Usuario> findByRol_Id(Long rolId);
}
