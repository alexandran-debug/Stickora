package cl.gpp.practicas.service;

import java.util.List;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.gpp.practicas.audit.AuditoriaService;
import cl.gpp.practicas.model.PracticaProfesional;
import cl.gpp.practicas.repository.PracticaProfesionalRepository;

/**
 * Gestiona las operaciones de las prácticas profesionales.
 */
@Service
@Transactional
public class PracticaProfesionalService {

    private final PracticaProfesionalRepository practicaRepository;
    private final AuditoriaService auditoriaService;

    public PracticaProfesionalService(
            PracticaProfesionalRepository practicaRepository,
            AuditoriaService auditoriaService) {
        this.practicaRepository = practicaRepository;
        this.auditoriaService = auditoriaService;
    }

    public PracticaProfesional guardar(PracticaProfesional practica) {
        validarPractica(practica);

        PracticaProfesional guardada = practicaRepository.save(practica);

        auditoriaService.registrar(
                "CREAR",
                "PracticaProfesional",
                guardada.getId(),
                "Se creó una práctica profesional."
        );

        return guardada;
    }

    @Transactional(readOnly = true)
    public List<PracticaProfesional> listarTodas() {
        return practicaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<PracticaProfesional> listarPorEstudiante(Long estudianteId) {
        return practicaRepository.findByEstudianteId(estudianteId);
    }

    @Transactional(readOnly = true)
    public List<PracticaProfesional> listarPorProfesor(Long profesorId) {
        return practicaRepository.findByProfesorSupervisorId(profesorId);
    }

    @Transactional(readOnly = true)
    public PracticaProfesional buscarPorId(Long id) {
        return practicaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "No se encontró la práctica con ID: " + id));
    }

    public PracticaProfesional actualizar(
            Long id, PracticaProfesional datos) {

        validarPractica(datos);

        PracticaProfesional practica = buscarPorId(id);

        practica.setFechaInicio(datos.getFechaInicio());
        practica.setFechaTermino(datos.getFechaTermino());
        practica.setDescripcionActividades(datos.getDescripcionActividades());
        practica.setEstado(datos.getEstado());
        practica.setEstudiante(datos.getEstudiante());
        practica.setProfesorSupervisor(datos.getProfesorSupervisor());
        practica.setEmpresa(datos.getEmpresa());
        practica.setJefeDirecto(datos.getJefeDirecto());

        PracticaProfesional actualizada = practicaRepository.save(practica);

        auditoriaService.registrar(
                "ACTUALIZAR",
                "PracticaProfesional",
                actualizada.getId(),
                "Se actualizaron los datos de una práctica profesional."
        );

        return actualizada;
    }

    public void eliminar(Long id) {
        PracticaProfesional practica = buscarPorId(id);

        practicaRepository.delete(practica);

        auditoriaService.registrar(
                "ELIMINAR",
                "PracticaProfesional",
                id,
                "Se eliminó una práctica profesional."
        );
    }

    private void validarPractica(PracticaProfesional practica) {

        if (practica == null) {
            throw new IllegalArgumentException(
                    "Los datos de la práctica son obligatorios.");
        }

        if (practica.getFechaInicio() == null
                || practica.getFechaTermino() == null) {
            throw new IllegalArgumentException(
                    "Las fechas de inicio y término son obligatorias.");
        }

        if (practica.getFechaTermino().isBefore(practica.getFechaInicio())) {
            throw new IllegalArgumentException(
                    "La fecha de término no puede ser anterior a la fecha de inicio.");
        }

        if (practica.getEstudiante() == null
                || practica.getProfesorSupervisor() == null
                || practica.getEmpresa() == null
                || practica.getJefeDirecto() == null) {
            throw new IllegalArgumentException(
                    "La práctica debe tener estudiante, profesor supervisor, empresa y jefe directo.");
        }
    }
}
