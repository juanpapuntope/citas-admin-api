package pe.edu.senati.citas_admin_api.auditoria.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import jakarta.persistence.criteria.Predicate;
import pe.edu.senati.citas_admin_api.auditoria.dto.AuditoriaDTO;
import pe.edu.senati.citas_admin_api.auditoria.dto.AuditoriaRegistroDTO;
import pe.edu.senati.citas_admin_api.auditoria.entity.Auditoria;
import pe.edu.senati.citas_admin_api.auditoria.repository.AuditoriaRepository;
import pe.edu.senati.citas_admin_api.usuarios.repository.UsuarioRepository;

/** Lógica y reglas de negocio para auditoría (consulta y registro de acciones). */
@Service
@Transactional
public class AuditoriaService {

    private static final Set<String> ACCIONES_VALIDAS = Set.of("LOGIN", "CREAR", "ACTUALIZAR", "ELIMINAR");

    private final AuditoriaRepository auditoriaRepository;
    private final UsuarioRepository usuarioRepository;

    public AuditoriaService(AuditoriaRepository auditoriaRepository, UsuarioRepository usuarioRepository) {
        this.auditoriaRepository = auditoriaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * Consulta registros de auditoría aplicando filtros opcionales (usuarioId, desde, hasta).
     * Los resultados vienen ordenados con los más recientes primero.
     */
    @Transactional(readOnly = true)
    public List<AuditoriaDTO> listar(Long usuarioId, LocalDate desde, LocalDate hasta) {
        Specification<Auditoria> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (usuarioId != null) {
                predicates.add(cb.equal(root.get("usuarioId"), usuarioId));
            }
            if (desde != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("fecha"), desde.atStartOfDay()));
            }
            if (hasta != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("fecha"), hasta.atTime(LocalTime.MAX)));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Sort sort = Sort.by(Sort.Direction.DESC, "fecha").and(Sort.by(Sort.Direction.DESC, "id"));
        return auditoriaRepository.findAll(spec, sort).stream()
            .map(this::aDTO)
            .toList();
    }

    /**
     * Registra una acción de auditoría.
     * Valida que la acción sea válida y que el usuario exista (400 si falla).
     * La fecha es asignada automáticamente por el servidor.
     */
    public AuditoriaDTO registrar(AuditoriaRegistroDTO dto) {
        if (dto == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Los datos de auditoría son obligatorios");
        }

        String accionNormalizada = dto.accion() != null ? dto.accion().trim().toUpperCase() : null;
        if (accionNormalizada == null || !ACCIONES_VALIDAS.contains(accionNormalizada)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La acción solo puede ser LOGIN, CREAR, ACTUALIZAR o ELIMINAR");
        }

        if (dto.usuarioId() == null || !usuarioRepository.existsById(dto.usuarioId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El usuarioId no existe");
        }

        Auditoria auditoria = new Auditoria();
        auditoria.setUsuarioId(dto.usuarioId());
        auditoria.setAccion(accionNormalizada);
        auditoria.setTabla(dto.tabla());
        auditoria.setRegistroId(dto.registroId());
        auditoria.setFecha(LocalDateTime.now());

        Auditoria guardada = auditoriaRepository.save(auditoria);
        return aDTO(guardada);
    }

    private AuditoriaDTO aDTO(Auditoria e) {
        return new AuditoriaDTO(
            e.getId(),
            e.getUsuarioId(),
            e.getAccion(),
            e.getTabla(),
            e.getRegistroId(),
            e.getFecha()
        );
    }
}
