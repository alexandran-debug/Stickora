package cl.gpp.practicas.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Representa a los estudiantes que realizan
 * prácticas profesionales.
 */
@Entity
@Table(name = "estudiantes")
public class Estudiante extends Persona {

    @NotBlank(message = "La carrera es obligatoria")
    @Size(max = 120)
    @Column(nullable = false, length = 120)
    private String carrera;

    @NotBlank(message = "El número de matrícula es obligatorio")
    @Size(max = 30, message = "La matrícula no puede superar los 30 caracteres")
    @Column(nullable = false, unique = true, length = 30)
    private String matricula;

    public Estudiante() {
        super();
    }

    public Estudiante(String nombreCompleto, String correo,
                      String telefono, String carrera, String matricula) {
        super(nombreCompleto, correo, telefono);
        this.carrera = carrera;
        this.matricula = matricula;
    }

    public String getCarrera() {
        return carrera;
    }

    public void setCarrera(String carrera) {
        this.carrera = carrera;
    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }
}
