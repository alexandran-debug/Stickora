package cl.gpp.practicas.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import cl.gpp.practicas.model.Estudiante;
import cl.gpp.practicas.service.AutorizacionService;
import cl.gpp.practicas.service.EstudianteService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/practicas/estudiantes")
public class EstudianteController {

    private final EstudianteService estudianteService;
    private final AutorizacionService autorizacionService;

    public EstudianteController(
            EstudianteService estudianteService,
            AutorizacionService autorizacionService) {
        this.estudianteService = estudianteService;
        this.autorizacionService = autorizacionService;
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('ESTUDIANTE')")
    public ResponseEntity<Estudiante> miPerfil(
            Authentication authentication) {
        return ResponseEntity.ok(
                autorizacionService.obtenerEstudiante(authentication));
    }

    @PostMapping
    @PreAuthorize("hasRole('PROFESOR')")
    public ResponseEntity<Estudiante> crear(
            @Valid @RequestBody Estudiante estudiante) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(estudianteService.guardar(estudiante));
    }

    @GetMapping
    @PreAuthorize("hasRole('PROFESOR')")
    public ResponseEntity<List<Estudiante>> listar() {
        return ResponseEntity.ok(estudianteService.listarTodos());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('PROFESOR')")
    public ResponseEntity<Estudiante> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(estudianteService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('PROFESOR')")
    public ResponseEntity<Estudiante> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody Estudiante estudiante) {
        return ResponseEntity.ok(
                estudianteService.actualizar(id, estudiante));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('PROFESOR')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        estudianteService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
