package cl.stickora.album;

import cl.stickora.auditoria.AuditoriaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AlbumServiceTest {

    @Mock
    private AlbumRepository repository;

    @Mock
    private AuditoriaService auditoria;

    private AlbumService service;

    @BeforeEach
    void configurar() {
        service = new AlbumService(repository, auditoria);
    }

    @Test
    void debeCrearAlbumYRegistrarAuditoria() {
        AlbumRequest request = new AlbumRequest(
            "Coleccion de prueba",
            "Descripcion del album",
            "Stickora",
            LocalDate.of(2026, 12, 23),
            ""
        );

        when(repository.existsByNombreIgnoreCase("Coleccion de prueba"))
            .thenReturn(false);

        when(repository.save(any(Album.class))).thenAnswer(invocation -> {
            Album album = invocation.getArgument(0);
            album.setId(10L);
            return album;
        });

        AlbumResponse respuesta = service.crear(request);

        assertThat(respuesta.id()).isEqualTo(10L);
        assertThat(respuesta.nombre()).isEqualTo("Coleccion de prueba");
        assertThat(respuesta.editorial()).isEqualTo("Stickora");

        verify(repository).save(any(Album.class));
        verify(auditoria).registrar(
            eq("CREAR"),
            eq("ALBUM"),
            eq(10L),
            contains("Coleccion de prueba")
        );
    }

    @Test
    void noDebeCrearAlbumConNombreDuplicado() {
        AlbumRequest request = new AlbumRequest(
            "Coleccion existente",
            "Descripcion",
            "Stickora",
            LocalDate.of(2026, 12, 23),
            ""
        );

        when(repository.existsByNombreIgnoreCase("Coleccion existente"))
            .thenReturn(true);

        assertThrows(
            IllegalArgumentException.class,
            () -> service.crear(request)
        );

        verify(repository, never()).save(any(Album.class));
        verifyNoInteractions(auditoria);
    }

    @Test
    void debeEliminarAlbumYRegistrarAuditoria() {
        Album album = new Album();
        album.setId(15L);
        album.setNombre("Album para eliminar");

        when(repository.findById(15L)).thenReturn(java.util.Optional.of(album));

        service.eliminar(15L);

        verify(repository).delete(album);
        verify(auditoria).registrar(
            eq("ELIMINAR"),
            eq("ALBUM"),
            eq(15L),
            contains("Album para eliminar")
        );
    }
}