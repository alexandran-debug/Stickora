package cl.stickora.imagen;

import cl.stickora.carta.CartaPokemonService;
import cl.stickora.carta.CartaResponse;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/cartas")
public class CartaImagenController {

    private final CartaPokemonService cartaService;
    private final ImagenStorageService imagenStorage;

    public CartaImagenController(
            CartaPokemonService cartaService,
            ImagenStorageService imagenStorage) {
        this.cartaService = cartaService;
        this.imagenStorage = imagenStorage;
    }

    @PostMapping(value = "/{id}/imagen", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public CartaResponse subirImagen(
            @PathVariable Long id,
            @RequestParam("imagen") MultipartFile imagen) {

        CartaResponse anterior = cartaService.obtener(id);
        String nuevaUrl = imagenStorage.guardar(imagen);
        CartaResponse actualizada;

        try {
            actualizada = cartaService.actualizarImagen(id, nuevaUrl);
        } catch (RuntimeException ex) {
            imagenStorage.eliminar(nuevaUrl);
            throw ex;
        }

        if (anterior.imagenUrl() != null &&
                !anterior.imagenUrl().equals(nuevaUrl)) {
            imagenStorage.eliminar(anterior.imagenUrl());
        }

        return actualizada;
    }
}