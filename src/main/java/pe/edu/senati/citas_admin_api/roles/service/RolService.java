package pe.edu.senati.citas_admin_api.roles.service;

import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.senati.citas_admin_api.roles.dto.RolRequest;
import pe.edu.senati.citas_admin_api.roles.dto.RolResponse;
import pe.edu.senati.citas_admin_api.roles.entity.Rol;
import pe.edu.senati.citas_admin_api.roles.repository.RolRepository;

@Service
@Transactional(readOnly = true)
public class RolService {

    private final RolRepository rolRepository;

    public RolService(RolRepository rolRepository) {
        this.rolRepository = rolRepository;
    }

    public List<RolResponse> listar() {
        return rolRepository.findAll(Sort.by("id")).stream()
                .map(this::respuesta)
                .toList();
    }

    public RolResponse buscar(Long id) {
        return respuesta(obtener(id));
    }

    @Transactional
    public RolResponse crear(RolRequest request) {
        if (rolRepository.existsByNombre(request.nombre())) {
            throw nombreRepetido();
        }
        Rol rol = new Rol();
        rol.setNombre(request.nombre());
        return guardar(rol);
    }

    @Transactional
    public RolResponse actualizar(Long id, RolRequest request) {
        Rol rol = obtener(id);
        if (rolRepository.existsByNombreAndIdNot(request.nombre(), id)) {
            throw nombreRepetido();
        }
        rol.setNombre(request.nombre());
        return guardar(rol);
    }

    @Transactional
    public void eliminar(Long id) {
        Rol rol = obtener(id);
        try {
            rolRepository.delete(rol);
            // Ejecutar el DELETE aquí permite convertir la restricción FK en un 409.
            rolRepository.flush();
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede eliminar un rol que tiene usuarios", exception);
        }
    }

    private Rol obtener(Long id) {
        return rolRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "No existe el rol con id " + id));
    }

    private RolResponse guardar(Rol rol) {
        try {
            return respuesta(rolRepository.saveAndFlush(rol));
        } catch (DataIntegrityViolationException exception) {
            // La restricción UNIQUE también cubre peticiones simultáneas.
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe un rol con ese nombre", exception);
        }
    }

    private ResponseStatusException nombreRepetido() {
        return new ResponseStatusException(HttpStatus.CONFLICT,
                "Ya existe un rol con ese nombre");
    }

    private RolResponse respuesta(Rol rol) {
        return new RolResponse(rol.getId(), rol.getNombre());
    }
}
