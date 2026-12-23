package cl.gpp.practicas.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import cl.gpp.practicas.model.Empresa;
import cl.gpp.practicas.service.EmpresaService;

import jakarta.validation.Valid;

/**
 * Expone las operaciones CRUD de las empresas colaboradoras.
 */
@RestController
@RequestMapping("/api/practicas/empresas")
@PreAuthorize("hasRole('PROFESOR')")
public class EmpresaController {

    private final EmpresaService empresaService;

    public EmpresaController(EmpresaService empresaService) {
        this.empresaService = empresaService;
    }

    @PostMapping
    public ResponseEntity<Empresa> crear(@Valid @RequestBody Empresa empresa) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(empresaService.guardar(empresa));
    }

    @GetMapping
    public ResponseEntity<List<Empresa>> listar() {
        return ResponseEntity.ok(empresaService.listarTodas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Empresa> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(empresaService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Empresa> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody Empresa empresa) {
        return ResponseEntity.ok(empresaService.actualizar(id, empresa));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        empresaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
