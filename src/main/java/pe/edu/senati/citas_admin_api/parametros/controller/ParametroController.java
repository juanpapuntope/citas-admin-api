package pe.edu.senati.citas_admin_api.parametros.controller;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.senati.citas_admin_api.parametros.dto.ParametroRequestDto;
import pe.edu.senati.citas_admin_api.parametros.dto.ParametroResponseDto;
import pe.edu.senati.citas_admin_api.parametros.service.ParametroService;

@RestController
@RequestMapping("/api/parametros")
public class ParametroController {

    private final ParametroService parametroService;

    public ParametroController(ParametroService parametroService) {
        this.parametroService = parametroService;
    }

    @GetMapping
    public List<ParametroResponseDto> listar() {
        return parametroService.listarTodos();
    }

    @GetMapping("/buscar")
    public List<ParametroResponseDto> buscar(@RequestParam(name = "texto", required = false) String texto) {
        return parametroService.buscar(texto);
    }

    @GetMapping("/{id}")
    public ParametroResponseDto obtenerPorId(@PathVariable Long id) {
        return parametroService.obtenerPorId(id);
    }

    @PostMapping
    public ResponseEntity<ParametroResponseDto> crear(@Valid @RequestBody ParametroRequestDto request) {
        ParametroResponseDto creado = parametroService.crear(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ParametroResponseDto> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody ParametroRequestDto request) {
        ParametroResponseDto actualizado = parametroService.actualizar(id, request);
        return ResponseEntity.ok(actualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        parametroService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
