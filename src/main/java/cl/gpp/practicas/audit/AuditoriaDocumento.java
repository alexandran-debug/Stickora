package cl.gpp.practicas.audit;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "auditoria_practicas")
public class AuditoriaDocumento {

    @Id
    private String id;

    private String accion;
    private String entidad;
    private Long entidadId;
    private String usuario;
    private Instant fechaHora;
    private String detalles;

    public AuditoriaDocumento() {
    }

    public AuditoriaDocumento(String accion, String entidad, Long entidadId,
                              String usuario, String detalles) {
        this.accion = accion;
        this.entidad = entidad;
        this.entidadId = entidadId;
        this.usuario = usuario;
        this.detalles = detalles;
        this.fechaHora = Instant.now();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getAccion() {
        return accion;
    }

    public void setAccion(String accion) {
        this.accion = accion;
    }

    public String getEntidad() {
        return entidad;
    }

    public void setEntidad(String entidad) {
        this.entidad = entidad;
    }

    public Long getEntidadId() {
        return entidadId;
    }

    public void setEntidadId(Long entidadId) {
        this.entidadId = entidadId;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public Instant getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(Instant fechaHora) {
        this.fechaHora = fechaHora;
    }

    public String getDetalles() {
        return detalles;
    }

    public void setDetalles(String detalles) {
        this.detalles = detalles;
    }
}
