package cl.stickora.carta;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
public class CartaPokemonController {

    private final CartaPokemonService service;

    public CartaPokemonController(CartaPokemonService service) {
        this.service = service;
    }

    @GetMapping("/api/albumes/{albumId}/cartas")
    public List<CartaResponse> listar(@PathVariable Long albumId) {
        return service.listar(albumId);
    }

    @PostMapping("/api/albumes/{albumId}/cartas")
    @ResponseStatus(HttpStatus.CREATED)
    public CartaResponse crear(@PathVariable Long albumId,
                               @Valid @RequestBody CartaRequest request) {
        return service.crear(albumId, request);
    }

    @GetMapping("/api/albumes/{albumId}/cartas/faltantes")
    public List<CartaResponse> faltantes(@PathVariable Long albumId) {
        return service.listarFaltantes(albumId);
    }

    @GetMapping("/api/albumes/{albumId}/cartas/repetidas")
    public List<CartaResponse> repetidas(@PathVariable Long albumId) {
        return service.listarRepetidas(albumId);
    }

    @PostMapping("/api/albumes/{albumId}/cartas/carga-masiva")
    @ResponseStatus(HttpStatus.CREATED)
    public CargaMasivaResponse cargaMasiva(@PathVariable Long albumId,
                                           @Valid @RequestBody CargaMasivaRequest request) {
        return service.cargarMasivamente(albumId, request);
    }

    @GetMapping("/api/cartas/{id}")
    public CartaResponse obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PutMapping("/api/cartas/{id}")
    public CartaResponse actualizar(@PathVariable Long id,
                                    @Valid @RequestBody CartaRequest request) {
        return service.actualizar(id, request);
    }

    @DeleteMapping("/api/cartas/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}