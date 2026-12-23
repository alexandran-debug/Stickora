package cl.stickora.carta;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CartaRequest(
    @NotBlank @Size(max = 30) String numero,
    @NotBlank @Size(max = 120) String nombre,
    @NotBlank @Size(max = 50) String tipo,
    @NotBlank @Size(max = 50) String rareza,
    @Size(max = 120) String edicion,
    @Size(max = 500) String imagenUrl,
    @NotNull @Min(0) Integer cantidadPoseida
) {}