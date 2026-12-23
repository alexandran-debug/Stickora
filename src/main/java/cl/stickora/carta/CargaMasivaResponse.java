package cl.stickora.carta;

import java.util.List;

public record CargaMasivaResponse(
    int totalIngresadas,
    List<CartaResponse> cartas
) {}