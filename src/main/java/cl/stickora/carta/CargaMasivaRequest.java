package cl.stickora.carta;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record CargaMasivaRequest(
    @NotEmpty
    @Size(max = 100, message = "La carga masiva no puede superar las 100 cartas")
    List<@NotNull @Valid CartaRequest> cartas
) {}