package cl.stickora.carta;

public record CartaResponse(
    Long id,
    Long albumId,
    String numero,
    String nombre,
    String tipo,
    String rareza,
    String edicion,
    String imagenUrl,
    Integer cantidadPoseida,
    Integer copiasExtra
) {}