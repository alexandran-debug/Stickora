package cl.stickora.imagen;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.UUID;

@Service
public class ImagenStorageService {

    private static final long TAMANO_MAXIMO = 5L * 1024 * 1024;
    private final Path directorio;

    public ImagenStorageService(
            @Value("${stickora.storage.upload-dir:uploads}") String uploadDir) {
        this.directorio = Path.of(uploadDir).toAbsolutePath().normalize();
    }

    public String guardar(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new IllegalArgumentException("Debes seleccionar una imagen.");
        }

        if (archivo.getSize() > TAMANO_MAXIMO) {
            throw new IllegalArgumentException("La imagen no puede superar los 5 MB.");
        }

        String tipo = archivo.getContentType();

        if (tipo == null || !tipo.matches("image/(jpeg|png|webp)")) {
            throw new IllegalArgumentException("Formato no permitido. Utiliza JPG, PNG o WEBP.");
        }

        try {
            byte[] contenido = archivo.getBytes();
            String extension = detectarExtension(contenido);

            if (extension == null) {
                throw new IllegalArgumentException("El archivo no contiene una imagen JPG, PNG o WEBP valida.");
            }

            Files.createDirectories(directorio);

            String nombre = UUID.randomUUID() + extension;
            Path destino = directorio.resolve(nombre).normalize();

            if (!destino.startsWith(directorio)) {
                throw new IllegalArgumentException("Ruta de archivo no valida.");
            }

            Files.write(destino, contenido, StandardOpenOption.CREATE_NEW);
            return "/uploads/" + nombre;

        } catch (IOException ex) {
            throw new IllegalStateException("No fue posible almacenar la imagen.", ex);
        }
    }

    public void eliminar(String url) {
        if (url == null || !url.startsWith("/uploads/")) {
            return;
        }

        try {
            String nombre = url.substring("/uploads/".length());

            if (nombre.isBlank() || nombre.contains("/") || nombre.contains("\\")) {
                return;
            }

            Path archivo = directorio.resolve(nombre).normalize();

            if (archivo.startsWith(directorio)) {
                Files.deleteIfExists(archivo);
            }

        } catch (IOException ex) {
            throw new IllegalStateException("No fue posible eliminar la imagen almacenada.", ex);
        }
    }

    private String detectarExtension(byte[] bytes) {
        if (bytes.length >= 3 &&
                (bytes[0] & 0xFF) == 0xFF &&
                (bytes[1] & 0xFF) == 0xD8 &&
                (bytes[2] & 0xFF) == 0xFF) {
            return ".jpg";
        }

        if (bytes.length >= 8 &&
                (bytes[0] & 0xFF) == 0x89 &&
                bytes[1] == 0x50 &&
                bytes[2] == 0x4E &&
                bytes[3] == 0x47 &&
                bytes[4] == 0x0D &&
                bytes[5] == 0x0A &&
                bytes[6] == 0x1A &&
                bytes[7] == 0x0A) {
            return ".png";
        }

        if (bytes.length >= 12 &&
                bytes[0] == 'R' && bytes[1] == 'I' &&
                bytes[2] == 'F' && bytes[3] == 'F' &&
                bytes[8] == 'W' && bytes[9] == 'E' &&
                bytes[10] == 'B' && bytes[11] == 'P') {
            return ".webp";
        }

        return null;
    }
}