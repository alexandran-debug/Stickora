package cl.gpp.practicas.service;


import jakarta.persistence.EntityNotFoundException;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.gpp.practicas.audit.AuditoriaService;
import cl.gpp.practicas.model.Estudiante;
import cl.gpp.practicas.repository.EstudianteRepository;
import cl.gpp.practicas.repository.PracticaProfesionalRepository;

/**
 * Gestiona las operaciones y reglas de negocio
 * relacionadas con los estudiantes.
 */
@Service
@Transactional
public class EstudianteService {

    private final EstudianteRepository estudianteRepository;
    private final PracticaProfesionalRepository practicaRepository;
    private final AuditoriaService auditoriaService;

    public EstudianteService(
            EstudianteRepository estudianteRepository,
            PracticaProfesionalRepository practicaRepository,
            AuditoriaService auditoriaService) {
        this.estudianteRepository = estudianteRepository;
        this.practicaRepository = practicaRepository;
        this.auditoriaService = auditoriaService;
    }

    public Estudiante guardar(Estudiante estudiante) {
        if (estudianteRepository.existsByMatricula(estudiante.getMatricula())) {
            throw new IllegalArgumentException(
                    "La matrÃ­cula ya se encuentra registrada.");
        }

        if (estudianteRepository.existsByCorreo(estudiante.getCorreo())) {
            throw new IllegalArgumentException(
                    "El correo ya se encuentra registrado.");
        }

        Estudiante estudianteGuardado = estudianteRepository.save(estudiante);

        auditoriaService.registrar(
                "CREAR",
                "ESTUDIANTE",
                estudianteGuardado.getId(),
                "Se registrÃ³ el estudiante: " + estudianteGuardado.getNombreCompleto()
        );

        return estudianteGuardado;
    }

    @Transactional(readOnly = true)
    public List<Estudiante> listarTodos() {
        return estudianteRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Estudiante buscarPorId(Long id) {
        return estudianteRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "No se encontrÃ³ el estudiante con ID: " + id));
    }

    public Estudiante actualizar(Long id, Estudiante datos) {
        Estudiante estudiante = buscarPorId(id);

        if (!estudiante.getMatricula().equals(datos.getMatricula())
                && estudianteRepository.existsByMatricula(datos.getMatricula())) {
            throw new IllegalArgumentException(
                    "La matrÃ­cula ya pertenece a otro estudiante.");
        }

        if (!estudiante.getCorreo().equals(datos.getCorreo())
                && estudianteRepository.existsByCorreo(datos.getCorreo())) {
            throw new IllegalArgumentException(
                    "El correo ya pertenece a otro estudiante.");
        }

        estudiante.setNombreCompleto(datos.getNombreCompleto());
        estudiante.setCorreo(datos.getCorreo());
        estudiante.setTelefono(datos.getTelefono());
        estudiante.setCarrera(datos.getCarrera());
        estudiante.setMatricula(datos.getMatricula());

        Estudiante estudianteActualizado = estudianteRepository.save(estudiante);

        auditoriaService.registrar(
                "ACTUALIZAR",
                "ESTUDIANTE",
                estudianteActualizado.getId(),
                "Se actualizaron los datos del estudiante: "
                        + estudianteActualizado.getNombreCompleto()
        );

        return estudianteActualizado;
    }

    public void eliminar(Long id) {

        if (practicaRepository.existsByEstudianteId(id)) {
            throw new IllegalArgumentException(
                    "No se puede eliminar el estudiante porque tiene prÃ¡cticas profesionales asociadas.");
        }

        Estudiante estudiante = buscarPorId(id);

        auditoriaService.registrar(
                "ELIMINAR",
                "ESTUDIANTE",
                estudiante.getId(),
                "Se eliminÃ³ el estudiante: " + estudiante.getNombreCompleto()
        );

        estudianteRepository.delete(estudiante);
    }
}
