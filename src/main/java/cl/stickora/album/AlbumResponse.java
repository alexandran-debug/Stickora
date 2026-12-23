package cl.stickora.album;

import java.time.LocalDate;

public record AlbumResponse(
    Long id,
    String nombre,
    String descripcion,
    String editorial,
    LocalDate fechaLanzamiento,
    String imagenUrl
) {}