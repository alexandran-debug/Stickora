package cl.stickora.album;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record AlbumRequest(
    @NotBlank @Size(max = 120) String nombre,
    @Size(max = 1000) String descripcion,
    @Size(max = 120) String editorial,
    @NotNull LocalDate fechaLanzamiento,
    @Size(max = 500) String imagenUrl
) {}