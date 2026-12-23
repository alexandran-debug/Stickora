package cl.gpp.practicas.model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.AssertTrue;

/**
 * Registra las prácticas profesionales y relaciona
 * estudiantes, profesores, empresas y jefes directos.
 */
@Entity
@Table(name = "practicas_profesionales")
public class PracticaProfesional {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "La fecha de inicio es obligatoria")
    @Column(nullable = false)
    private LocalDate fechaInicio;

    @NotNull(message = "La fecha de término es obligatoria")
    @Column(nullable = false)
    private LocalDate fechaTermino;

    @NotBlank(message = "La descripción de actividades es obligatoria")
    @Size(max = 2000)
    @Column(nullable = false, columnDefinition = "TEXT")
    private String descripcionActividades;

    @NotNull(message = "El estado es obligatorio")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoPractica estado = EstadoPractica.PENDIENTE;

    @NotNull(message = "Debe seleccionar un estudiante")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "estudiante_id", nullable = false)
    private Estudiante estudiante;

    @NotNull(message = "Debe seleccionar un profesor supervisor")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "profesor_id", nullable = false)
    private Profesor profesorSupervisor;

    @NotNull(message = "Debe seleccionar una empresa")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;

    @NotNull(message = "Debe registrar un jefe directo")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "jefe_directo_id", nullable = false)
    private JefeDirecto jefeDirecto;

    public PracticaProfesional() {
    }

    public Long getId() {
        return id;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaTermino() {
        return fechaTermino;
    }

    public void setFechaTermino(LocalDate fechaTermino) {
        this.fechaTermino = fechaTermino;
    }

    public String getDescripcionActividades() {
        return descripcionActividades;
    }

    public void setDescripcionActividades(String descripcionActividades) {
        this.descripcionActividades = descripcionActividades;
    }

    public EstadoPractica getEstado() {
        return estado;
    }

    public void setEstado(EstadoPractica estado) {
        this.estado = estado;
    }

    public Estudiante getEstudiante() {
        return estudiante;
    }

    public void setEstudiante(Estudiante estudiante) {
        this.estudiante = estudiante;
    }

    public Profesor getProfesorSupervisor() {
        return profesorSupervisor;
    }

    public void setProfesorSupervisor(Profesor profesorSupervisor) {
        this.profesorSupervisor = profesorSupervisor;
    }

    public Empresa getEmpresa() {
        return empresa;
    }

    public void setEmpresa(Empresa empresa) {
        this.empresa = empresa;
    }

    public JefeDirecto getJefeDirecto() {
        return jefeDirecto;
    }

    public void setJefeDirecto(JefeDirecto jefeDirecto) {
        this.jefeDirecto = jefeDirecto;
    }
        /**
     * Comprueba que la fecha de término no sea anterior
     * a la fecha de inicio de la práctica.
     */
    @AssertTrue(message = "La fecha de término no puede ser anterior a la fecha de inicio")
    public boolean isRangoFechasValido() {
        if (fechaInicio == null || fechaTermino == null) {
            return true;
        }

        return !fechaTermino.isBefore(fechaInicio);
    }
}
