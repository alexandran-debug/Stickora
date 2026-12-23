package cl.stickora.imagen;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ImagenStorageServiceTest {

    @TempDir
    Path directorioTemporal;

    @Test
    void debeGuardarImagenWebpYDevolverSuUrl() throws Exception {
        ImagenStorageService servicio =
            new ImagenStorageService(directorioTemporal.toString());

        byte[] contenido = {
            0x52, 0x49, 0x46, 0x46, 0x00, 0x00,
            0x00, 0x00, 0x57, 0x45, 0x42, 0x50
        };

        MockMultipartFile archivo = new MockMultipartFile(
            "imagen", "pikachu.webp", "image/webp", contenido
        );

        String url = servicio.guardar(archivo);
        String nombre = url.substring("/uploads/".length());

        assertTrue(url.startsWith("/uploads/"));
        assertTrue(url.endsWith(".webp"));
        assertTrue(Files.exists(directorioTemporal.resolve(nombre)));
        assertArrayEquals(contenido,
            Files.readAllBytes(directorioTemporal.resolve(nombre)));
    }

    @Test
    void noDebeAceptarContenidoQueNoSeaUnaImagenValida() {
        ImagenStorageService servicio =
            new ImagenStorageService(directorioTemporal.toString());

        MockMultipartFile archivo = new MockMultipartFile(
            "imagen", "falso.webp", "image/webp",
            "esto no es una imagen".getBytes()
        );

        assertThrows(IllegalArgumentException.class,
            () -> servicio.guardar(archivo));
    }

    @Test
    void noDebeAceptarFormatosNoPermitidos() {
        ImagenStorageService servicio =
            new ImagenStorageService(directorioTemporal.toString());

        MockMultipartFile archivo = new MockMultipartFile(
            "imagen", "archivo.gif", "image/gif",
            new byte[] {1, 2, 3}
        );

        assertThrows(IllegalArgumentException.class,
            () -> servicio.guardar(archivo));
    }

    @Test
    void debeEliminarUnaImagenAlmacenada() throws Exception {
        ImagenStorageService servicio =
            new ImagenStorageService(directorioTemporal.toString());

        byte[] contenido = {
            0x52, 0x49, 0x46, 0x46, 0x00, 0x00,
            0x00, 0x00, 0x57, 0x45, 0x42, 0x50
        };

        MockMultipartFile archivo = new MockMultipartFile(
            "imagen", "pikachu.webp", "image/webp", contenido
        );

        String url = servicio.guardar(archivo);
        Path ruta = directorioTemporal.resolve(
            url.substring("/uploads/".length())
        );

        assertTrue(Files.exists(ruta));

        servicio.eliminar(url);

        assertFalse(Files.exists(ruta));
    }

    @Test
    void noDebeAceptarArchivosMayoresDeCincoMegabytes() {
        ImagenStorageService servicio =
            new ImagenStorageService(directorioTemporal.toString());

        byte[] contenido = new byte[5 * 1024 * 1024 + 1];

        MockMultipartFile archivo = new MockMultipartFile(
            "imagen", "grande.webp", "image/webp", contenido
        );

        assertThrows(IllegalArgumentException.class,
            () -> servicio.guardar(archivo));
    }
}