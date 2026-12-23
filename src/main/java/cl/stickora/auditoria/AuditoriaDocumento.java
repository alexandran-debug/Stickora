package cl.stickora.auditoria;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.Instant;

@Document(collection = "auditoria_stickora")
public class AuditoriaDocumento {

    @Id
    private String id;

    private String accion;
    private String entidad;
    private Long entidadId;
    private String usuario;
    private String detalle;
    private Instant fechaHora;

    public AuditoriaDocumento() {}

    public AuditoriaDocumento(String accion, String entidad, Long entidadId,
                              String usuario, String detalle, Instant fechaHora) {
        this.accion = accion;
        this.entidad = entidad;
        this.entidadId = entidadId;
        this.usuario = usuario;
        this.detalle = detalle;
        this.fechaHora = fechaHora;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getAccion() { return accion; }
    public void setAccion(String accion) { this.accion = accion; }
    public String getEntidad() { return entidad; }
    public void setEntidad(String entidad) { this.entidad = entidad; }
    public Long getEntidadId() { return entidadId; }
    public void setEntidadId(Long entidadId) { this.entidadId = entidadId; }
    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }
    public String getDetalle() { return detalle; }
    public void setDetalle(String detalle) { this.detalle = detalle; }
    public Instant getFechaHora() { return fechaHora; }
    public void setFechaHora(Instant fechaHora) { this.fechaHora = fechaHora; }
}