package cl.gpp.practicas.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Representa a los profesores supervisores
 * de las prácticas profesionales.
 */
@Entity
@Table(name = "profesores")
public class Profesor extends Persona {

    @NotBlank(message = "El departamento es obligatorio")
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String departamento;

    @NotBlank(message = "El código institucional es obligatorio")
    @Size(max = 30, message = "El código institucional no puede superar los 30 caracteres")
    @Column(nullable = false, unique = true, length = 30)
    private String codigoInstitucional;

    public Profesor() {
        super();
    }

    public Profesor(String nombreCompleto, String correo,
                    String telefono, String departamento,
                    String codigoInstitucional) {
        super(nombreCompleto, correo, telefono);
        this.departamento = departamento;
        this.codigoInstitucional = codigoInstitucional;
    }

    public String getDepartamento() {
        return departamento;
    }

    public void setDepartamento(String departamento) {
        this.departamento = departamento;
    }

    public String getCodigoInstitucional() {
        return codigoInstitucional;
    }

    public void setCodigoInstitucional(String codigoInstitucional) {
        this.codigoInstitucional = codigoInstitucional;
    }
}
