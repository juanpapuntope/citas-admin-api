package pe.edu.senati.citas_admin_api.parametros.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.edu.senati.citas_admin_api.parametros.entity.Parametro;

public interface ParametroRepository extends JpaRepository<Parametro, Long> {

    List<Parametro> findAllByOrderByClaveAsc();

    Optional<Parametro> findByClave(String clave);

    boolean existsByClave(String clave);

    @Query("SELECT p FROM Parametro p WHERE LOWER(p.clave) LIKE LOWER(CONCAT('%', :texto, '%')) " +
           "OR LOWER(COALESCE(p.descripcion, '')) LIKE LOWER(CONCAT('%', :texto, '%')) " +
           "ORDER BY p.clave ASC")
    List<Parametro> buscarPorTexto(@Param("texto") String texto);
}
