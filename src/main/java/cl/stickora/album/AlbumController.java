package cl.stickora.album;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/albumes")
public class AlbumController {

    private final AlbumService service;

    public AlbumController(AlbumService service) {
        this.service = service;
    }

    @GetMapping
    public List<AlbumResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public AlbumResponse obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AlbumResponse crear(@Valid @RequestBody AlbumRequest request) {
        return service.crear(request);
    }

    @PutMapping("/{id}")
    public AlbumResponse actualizar(@PathVariable Long id,
                                    @Valid @RequestBody AlbumRequest request) {
        return service.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}