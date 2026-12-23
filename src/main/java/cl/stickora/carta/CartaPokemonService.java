package cl.stickora.carta;

import cl.stickora.album.Album;
import cl.stickora.album.AlbumService;
import cl.stickora.auditoria.AuditoriaService;
import cl.stickora.comun.RecursoNoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@Transactional
public class CartaPokemonService {

    private final CartaPokemonRepository repository;
    private final AlbumService albumService;
    private final AuditoriaService auditoria;

    public CartaPokemonService(CartaPokemonRepository repository,
                               AlbumService albumService,
                               AuditoriaService auditoria) {
        this.repository = repository;
        this.albumService = albumService;
        this.auditoria = auditoria;
    }

    public List<CartaResponse> listar(Long albumId) {
        albumService.buscar(albumId);
        return repository.findByAlbumId(albumId).stream().map(this::convertir).toList();
    }

    public CartaResponse obtener(Long id) {
        return convertir(buscar(id));
    }

    public CartaResponse crear(Long albumId, CartaRequest request) {
        Album album = albumService.buscar(albumId);
        validarNumeroUnico(albumId, request.numero(), null);

        CartaPokemon carta = new CartaPokemon();
        carta.setAlbum(album);
        aplicar(carta, request);

        CartaPokemon guardada = repository.save(carta);
        auditoria.registrar("CREAR", "CARTA", guardada.getId(),
            "Se creó la carta " + guardada.getNumero() + " - " + guardada.getNombre()
                + " en el álbum " + album.getNombre());
        return convertir(guardada);
    }

    public CartaResponse actualizar(Long id, CartaRequest request) {
        CartaPokemon carta = buscar(id);
        validarNumeroUnico(carta.getAlbum().getId(), request.numero(), id);

        aplicar(carta, request);
        CartaPokemon actualizada = repository.save(carta);
        auditoria.registrar("ACTUALIZAR", "CARTA", id,
            "Se actualizaron los datos de la carta " + actualizada.getNumero());
        return convertir(actualizada);
    }

    public CartaResponse actualizarImagen(Long id, String imagenUrl) {
        CartaPokemon carta = buscar(id);
        carta.setImagenUrl(imagenUrl);

        CartaPokemon actualizada = repository.save(carta);

        auditoria.registrar("ACTUALIZAR_IMAGEN", "CARTA", id,
            "Se actualizó la imagen de la carta " + actualizada.getNumero());

        return convertir(actualizada);
    }
    public void eliminar(Long id) {
        CartaPokemon carta = buscar(id);
        String numero = carta.getNumero();
        repository.delete(carta);
        auditoria.registrar("ELIMINAR", "CARTA", id,
            "Se eliminó la carta número " + numero);
    }

    public List<CartaResponse> listarFaltantes(Long albumId) {
        albumService.buscar(albumId);
        return repository.findByAlbumIdAndCantidadPoseida(albumId, 0)
            .stream().map(this::convertir).toList();
    }

    public List<CartaResponse> listarRepetidas(Long albumId) {
        albumService.buscar(albumId);
        return repository.findByAlbumIdAndCantidadPoseidaGreaterThan(albumId, 1)
            .stream().map(this::convertir).toList();
    }

    public CargaMasivaResponse cargarMasivamente(Long albumId, CargaMasivaRequest request) {
        Album album = albumService.buscar(albumId);
        Set<String> numeros = new HashSet<>();

        for (CartaRequest carta : request.cartas()) {
            String numeroNormalizado = carta.numero().trim().toLowerCase(Locale.ROOT);
            if (!numeros.add(numeroNormalizado)) {
                throw new IllegalArgumentException(
                    "El número de carta " + carta.numero() + " está repetido en la carga.");
            }
            validarNumeroUnico(albumId, carta.numero(), null);
        }

        List<CartaPokemon> cartasGuardadas = request.cartas().stream().map(item -> {
            CartaPokemon carta = new CartaPokemon();
            carta.setAlbum(album);
            aplicar(carta, item);
            return repository.save(carta);
        }).toList();

        auditoria.registrar("CARGA_MASIVA", "ALBUM", albumId,
            "Se ingresaron " + cartasGuardadas.size() + " cartas al álbum " + album.getNombre());

        List<CartaResponse> respuestas = cartasGuardadas.stream().map(this::convertir).toList();
        return new CargaMasivaResponse(respuestas.size(), respuestas);
    }

    private CartaPokemon buscar(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new RecursoNoEncontradoException("No existe la carta con ID " + id));
    }

    private void validarNumeroUnico(Long albumId, String numero, Long idActual) {
        boolean existe = repository.existsByAlbumIdAndNumeroIgnoreCase(albumId, numero.trim());

        if (existe) {
            boolean esLaMismaCarta = idActual != null
                && repository.findByAlbumId(albumId).stream()
                    .anyMatch(c -> c.getId().equals(idActual)
                        && c.getNumero().equalsIgnoreCase(numero.trim()));

            if (!esLaMismaCarta) {
                throw new IllegalArgumentException(
                    "Ya existe una carta con el número " + numero + " en este álbum.");
            }
        }
    }

    private void aplicar(CartaPokemon carta, CartaRequest request) {
        carta.setNumero(request.numero().trim());
        carta.setNombre(request.nombre().trim());
        carta.setTipo(request.tipo().trim());
        carta.setRareza(request.rareza().trim());
        carta.setEdicion(request.edicion());
        carta.setImagenUrl(request.imagenUrl());
        carta.setCantidadPoseida(request.cantidadPoseida());
    }

    private CartaResponse convertir(CartaPokemon carta) {
        int cantidad = carta.getCantidadPoseida() == null ? 0 : carta.getCantidadPoseida();
        return new CartaResponse(
            carta.getId(), carta.getAlbum().getId(), carta.getNumero(),
            carta.getNombre(), carta.getTipo(), carta.getRareza(),
            carta.getEdicion(), carta.getImagenUrl(), cantidad,
            Math.max(0, cantidad - 1)
        );
    }
}