package cl.stickora.carta;

import cl.stickora.album.Album;
import cl.stickora.album.AlbumService;
import cl.stickora.auditoria.AuditoriaService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartaPokemonServiceTest {

    @Mock
    private CartaPokemonRepository repository;

    @Mock
    private AlbumService albumService;

    @Mock
    private AuditoriaService auditoria;

    private CartaPokemonService service;
    private Album album;

    @BeforeEach
    void configurar() {
        service = new CartaPokemonService(
            repository,
            albumService,
            auditoria
        );

        album = new Album();
        album.setId(1L);
        album.setNombre("Album de prueba");
    }

    private CartaRequest crearRequest(
        String numero,
        String nombre,
        Integer cantidad
    ) {
        return new CartaRequest(
            numero,
            nombre,
            "Electrico",
            "Comun",
            "Edicion de prueba",
            "",
            cantidad
        );
    }

    private CartaPokemon crearCarta(
        Long id,
        String numero,
        String nombre,
        Integer cantidad
    ) {
        CartaPokemon carta = new CartaPokemon();
        carta.setId(id);
        carta.setNumero(numero);
        carta.setNombre(nombre);
        carta.setTipo("Electrico");
        carta.setRareza("Comun");
        carta.setEdicion("Edicion de prueba");
        carta.setCantidadPoseida(cantidad);
        carta.setAlbum(album);
        return carta;
    }

    @Test
    void debeCrearCartaYRegistrarAuditoria() {
        CartaRequest request = crearRequest("010", "Pikachu", 2);

        when(albumService.buscar(1L)).thenReturn(album);
        when(repository.existsByAlbumIdAndNumeroIgnoreCase(1L, "010"))
            .thenReturn(false);

        when(repository.save(any(CartaPokemon.class))).thenAnswer(invocation -> {
            CartaPokemon carta = invocation.getArgument(0);
            carta.setId(20L);
            return carta;
        });

        CartaResponse respuesta = service.crear(1L, request);

        assertThat(respuesta.id()).isEqualTo(20L);
        assertThat(respuesta.numero()).isEqualTo("010");
        assertThat(respuesta.nombre()).isEqualTo("Pikachu");
        assertThat(respuesta.cantidadPoseida()).isEqualTo(2);
        assertThat(respuesta.copiasExtra()).isEqualTo(1);

        verify(repository).save(any(CartaPokemon.class));
        verify(auditoria).registrar(
            eq("CREAR"),
            eq("CARTA"),
            eq(20L),
            contains("Pikachu")
        );
    }

    @Test
    void noDebeCrearCartaConNumeroDuplicado() {
        CartaRequest request = crearRequest("001", "Pikachu duplicado", 1);

        when(albumService.buscar(1L)).thenReturn(album);
        when(repository.existsByAlbumIdAndNumeroIgnoreCase(1L, "001"))
            .thenReturn(true);

        assertThrows(
            IllegalArgumentException.class,
            () -> service.crear(1L, request)
        );

        verify(repository, never()).save(any(CartaPokemon.class));
        verifyNoInteractions(auditoria);
    }

    @Test
    void debeListarCartasFaltantes() {
        CartaPokemon carta = crearCarta(30L, "002", "Charmander", 0);

        when(albumService.buscar(1L)).thenReturn(album);
        when(repository.findByAlbumIdAndCantidadPoseida(1L, 0))
            .thenReturn(List.of(carta));

        List<CartaResponse> resultado = service.listarFaltantes(1L);

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).nombre()).isEqualTo("Charmander");
        assertThat(resultado.get(0).cantidadPoseida()).isZero();
    }

    @Test
    void debeListarCartasRepetidasYCalcularCopiasExtra() {
        CartaPokemon carta = crearCarta(31L, "001", "Pikachu", 3);

        when(albumService.buscar(1L)).thenReturn(album);
        when(repository.findByAlbumIdAndCantidadPoseidaGreaterThan(1L, 1))
            .thenReturn(List.of(carta));

        List<CartaResponse> resultado = service.listarRepetidas(1L);

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).nombre()).isEqualTo("Pikachu");
        assertThat(resultado.get(0).cantidadPoseida()).isEqualTo(3);
        assertThat(resultado.get(0).copiasExtra()).isEqualTo(2);
    }

    @Test
    void debeCargarVariasCartasYRegistrarAuditoria() {
        CartaRequest primera = crearRequest("020", "Bulbasaur", 1);
        CartaRequest segunda = crearRequest("021", "Squirtle", 0);

        CargaMasivaRequest request = new CargaMasivaRequest(
            List.of(primera, segunda)
        );

        when(albumService.buscar(1L)).thenReturn(album);
        when(repository.existsByAlbumIdAndNumeroIgnoreCase(1L, "020"))
            .thenReturn(false);
        when(repository.existsByAlbumIdAndNumeroIgnoreCase(1L, "021"))
            .thenReturn(false);

        when(repository.save(any(CartaPokemon.class))).thenAnswer(invocation -> {
            CartaPokemon carta = invocation.getArgument(0);
            carta.setId(carta.getNumero().equals("020") ? 40L : 41L);
            return carta;
        });

        CargaMasivaResponse respuesta = service.cargarMasivamente(1L, request);

        assertThat(respuesta.totalIngresadas()).isEqualTo(2);
        assertThat(respuesta.cartas()).hasSize(2);

        verify(repository, times(2)).save(any(CartaPokemon.class));
        verify(auditoria).registrar(
            eq("CARGA_MASIVA"),
            eq("ALBUM"),
            eq(1L),
            contains("2 cartas")
        );
    }

    @Test
    void noDebeAceptarNumerosRepetidosEnLaMismaCargaMasiva() {
        CartaRequest primera = crearRequest("030", "Pikachu", 1);
        CartaRequest segunda = crearRequest("030", "Charmander", 1);

        CargaMasivaRequest request = new CargaMasivaRequest(
            List.of(primera, segunda)
        );

        when(albumService.buscar(1L)).thenReturn(album);

        assertThrows(
            IllegalArgumentException.class,
            () -> service.cargarMasivamente(1L, request)
        );

        verify(repository, never()).save(any(CartaPokemon.class));
        verifyNoInteractions(auditoria);
    }
}