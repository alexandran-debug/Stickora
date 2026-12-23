package cl.gpp.practicas.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import cl.gpp.practicas.model.JefeDirecto;
import cl.gpp.practicas.service.JefeDirectoService;

import jakarta.validation.Valid;

/**
 * Expone las operaciones CRUD de los jefes directos.
 */
@RestController
@RequestMapping("/api/practicas/jefes-directos")
@PreAuthorize("hasRole('PROFESOR')")
public class JefeDirectoController {

    private final JefeDirectoService jefeDirectoService;

    public JefeDirectoController(JefeDirectoService jefeDirectoService) {
        this.jefeDirectoService = jefeDirectoService;
    }

    @PostMapping
    public ResponseEntity<JefeDirecto> crear(
            @Valid @RequestBody JefeDirecto jefe) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(jefeDirectoService.guardar(jefe));
    }

    @GetMapping
    public ResponseEntity<List<JefeDirecto>> listar() {
        return ResponseEntity.ok(jefeDirectoService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<JefeDirecto> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(jefeDirectoService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<JefeDirecto> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody JefeDirecto jefe) {
        return ResponseEntity.ok(
                jefeDirectoService.actualizar(id, jefe));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        jefeDirectoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
