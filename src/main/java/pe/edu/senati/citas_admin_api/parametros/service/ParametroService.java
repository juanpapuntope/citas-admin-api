package pe.edu.senati.citas_admin_api.parametros.service;

import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.senati.citas_admin_api.parametros.dto.ParametroRequestDto;
import pe.edu.senati.citas_admin_api.parametros.dto.ParametroResponseDto;
import pe.edu.senati.citas_admin_api.parametros.entity.Parametro;
import pe.edu.senati.citas_admin_api.parametros.repository.ParametroRepository;

@Service
public class ParametroService {

    private final ParametroRepository parametroRepository;

    public ParametroService(ParametroRepository parametroRepository) {
        this.parametroRepository = parametroRepository;
    }

    @Transactional(readOnly = true)
    public List<ParametroResponseDto> listarTodos() {
        return parametroRepository.findAllByOrderByClaveAsc()
                .stream()
                .map(this::toResponseDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ParametroResponseDto> buscar(String texto) {
        if (texto == null || texto.isBlank()) {
            return listarTodos();
        }
        return parametroRepository.buscarPorTexto(texto.trim())
                .stream()
                .map(this::toResponseDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public ParametroResponseDto obtenerPorId(Long id) {
        Parametro parametro = parametroRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Parámetro no encontrado"));
        return toResponseDto(parametro);
    }

    @Transactional
    public ParametroResponseDto crear(ParametroRequestDto request) {
        if (parametroRepository.existsByClave(request.clave())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un parámetro con la clave: " + request.clave());
        }

        Parametro parametro = new Parametro();
        parametro.setClave(request.clave());
        parametro.setValor(request.valor());
        parametro.setDescripcion(request.descripcion());

        Parametro guardado = parametroRepository.save(parametro);
        return toResponseDto(guardado);
    }

    @Transactional
    public ParametroResponseDto actualizar(Long id, ParametroRequestDto request) {
        Parametro parametro = parametroRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Parámetro no encontrado"));

        parametroRepository.findByClave(request.clave()).ifPresent(otro -> {
            if (!otro.getId().equals(id)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un parámetro con la clave: " + request.clave());
            }
        });

        parametro.setClave(request.clave());
        parametro.setValor(request.valor());
        parametro.setDescripcion(request.descripcion());

        Parametro actualizado = parametroRepository.save(parametro);
        return toResponseDto(actualizado);
    }

    @Transactional
    public void eliminar(Long id) {
        Parametro parametro = parametroRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Parámetro no encontrado"));

        try {
            parametroRepository.delete(parametro);
            parametroRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No se puede eliminar: el parámetro está en uso");
        }
    }

    private ParametroResponseDto toResponseDto(Parametro parametro) {
        return new ParametroResponseDto(
                parametro.getId(),
                parametro.getClave(),
                parametro.getValor(),
                parametro.getDescripcion()
        );
    }
}
