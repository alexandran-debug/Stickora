package cl.gpp.practicas.controller;

import java.util.List;
import java.util.Objects;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import cl.gpp.practicas.model.Estudiante;
import cl.gpp.practicas.model.PracticaProfesional;
import cl.gpp.practicas.service.AutorizacionService;
import cl.gpp.practicas.service.PracticaProfesionalService;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Valid;
import jakarta.validation.Validator;

@RestController
@RequestMapping("/api/practicas")
public class PracticaProfesionalController {

    private final PracticaProfesionalService practicaService;
    private final AutorizacionService autorizacionService;
    private final Validator validator;

    public PracticaProfesionalController(
            PracticaProfesionalService practicaService,
            AutorizacionService autorizacionService,
            Validator validator) {
        this.practicaService = practicaService;
        this.autorizacionService = autorizacionService;
        this.validator = validator;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ESTUDIANTE', 'PROFESOR')")
    public ResponseEntity<PracticaProfesional> crear(
            @RequestBody PracticaProfesional practica,
            Authentication authentication) {

        boolean esEstudiante = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ESTUDIANTE"));

        if (esEstudiante) {
            Estudiante estudiante =
                    autorizacionService.obtenerEstudiante(authentication);
            practica.setEstudiante(estudiante);
            practica.setEstado(cl.gpp.practicas.model.EstadoPractica.PENDIENTE);
        }

        Set<ConstraintViolation<PracticaProfesional>> errores =
                validator.validate(practica);

        if (!errores.isEmpty()) {
            throw new ConstraintViolationException(errores);
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(practicaService.guardar(practica));
    }

    @GetMapping
    @PreAuthorize("hasRole('PROFESOR')")
    public ResponseEntity<List<PracticaProfesional>> listar() {
        return ResponseEntity.ok(practicaService.listarTodas());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ESTUDIANTE', 'PROFESOR')")
    public ResponseEntity<PracticaProfesional> buscar(
            @PathVariable Long id,
            Authentication authentication) {

        PracticaProfesional practica = practicaService.buscarPorId(id);

        boolean esEstudiante = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ESTUDIANTE"));

        if (esEstudiante) {
            Long estudianteId =
                    autorizacionService.obtenerEstudiante(authentication).getId();

            if (!Objects.equals(
                    practica.getEstudiante().getId(), estudianteId)) {
                return ResponseEntity.status(403).build();
            }
        }

        return ResponseEntity.ok(practica);
    }

    @GetMapping("/estudiante/{estudianteId}")
    @PreAuthorize("hasAnyRole('ESTUDIANTE', 'PROFESOR')")
    public ResponseEntity<List<PracticaProfesional>> listarPorEstudiante(
            @PathVariable Long estudianteId,
            Authentication authentication) {

        boolean esEstudiante = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ESTUDIANTE"));

        if (esEstudiante) {
            Long propioId =
                    autorizacionService.obtenerEstudiante(authentication).getId();

            if (!Objects.equals(estudianteId, propioId)) {
                return ResponseEntity.status(403).build();
            }
        }

        return ResponseEntity.ok(
                practicaService.listarPorEstudiante(estudianteId));
    }

    @GetMapping("/profesor/{profesorId}")
    @PreAuthorize("hasRole('PROFESOR')")
    public ResponseEntity<List<PracticaProfesional>> listarPorProfesor(
            @PathVariable Long profesorId) {
        return ResponseEntity.ok(
                practicaService.listarPorProfesor(profesorId));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('PROFESOR')")
    public ResponseEntity<PracticaProfesional> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody PracticaProfesional practica) {
        return ResponseEntity.ok(
                practicaService.actualizar(id, practica));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('PROFESOR')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        practicaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
