package cl.gpp.practicas.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import cl.gpp.practicas.model.Profesor;
import cl.gpp.practicas.service.ProfesorService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/practicas/profesores")
@PreAuthorize("hasRole('PROFESOR')")
public class ProfesorController {

    private final ProfesorService profesorService;

    public ProfesorController(ProfesorService profesorService) {
        this.profesorService = profesorService;
    }

    @PostMapping
    public ResponseEntity<Profesor> crear(
            @Valid @RequestBody Profesor profesor) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(profesorService.guardar(profesor));
    }

    @GetMapping
    public ResponseEntity<List<Profesor>> listar() {
        return ResponseEntity.ok(profesorService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Profesor> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(profesorService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Profesor> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody Profesor profesor) {
        return ResponseEntity.ok(
                profesorService.actualizar(id, profesor));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        profesorService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
