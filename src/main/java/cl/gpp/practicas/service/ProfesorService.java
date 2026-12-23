package cl.gpp.practicas.service;


import jakarta.persistence.EntityNotFoundException;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.gpp.practicas.audit.AuditoriaService;
import cl.gpp.practicas.model.Profesor;
import cl.gpp.practicas.repository.ProfesorRepository;
import cl.gpp.practicas.repository.PracticaProfesionalRepository;

/**
 * Gestiona las operaciones y reglas de negocio
 * relacionadas con los profesores supervisores.
 */
@Service
@Transactional
public class ProfesorService {

    private final ProfesorRepository profesorRepository;
    private final PracticaProfesionalRepository practicaRepository;
    private final AuditoriaService auditoriaService;

    public ProfesorService(
            ProfesorRepository profesorRepository,
            PracticaProfesionalRepository practicaRepository,
            AuditoriaService auditoriaService) {
        this.profesorRepository = profesorRepository;
        this.practicaRepository = practicaRepository;
        this.auditoriaService = auditoriaService;
    }

    public Profesor guardar(Profesor profesor) {
        if (profesorRepository.existsByCodigoInstitucional(
                profesor.getCodigoInstitucional())) {
            throw new IllegalArgumentException(
                    "El cÃ³digo institucional ya estÃ¡ registrado.");
        }

        if (profesorRepository.existsByCorreo(profesor.getCorreo())) {
            throw new IllegalArgumentException(
                    "El correo ya se encuentra registrado.");
        }

        Profesor profesorGuardado = profesorRepository.save(profesor);

        auditoriaService.registrar(
                "CREAR",
                "PROFESOR",
                profesorGuardado.getId(),
                "Se registrÃ³ el profesor: " + profesorGuardado.getNombreCompleto()
        );

        return profesorGuardado;
    }

    @Transactional(readOnly = true)
    public List<Profesor> listarTodos() {
        return profesorRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Profesor buscarPorId(Long id) {
        return profesorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "No se encontrÃ³ el profesor con ID: " + id));
    }

    public Profesor actualizar(Long id, Profesor datos) {
        Profesor profesor = buscarPorId(id);

        if (!profesor.getCodigoInstitucional().equals(
                datos.getCodigoInstitucional())
                && profesorRepository.existsByCodigoInstitucional(
                        datos.getCodigoInstitucional())) {
            throw new IllegalArgumentException(
                    "El cÃ³digo institucional ya pertenece a otro profesor.");
        }

        if (!profesor.getCorreo().equals(datos.getCorreo())
                && profesorRepository.existsByCorreo(datos.getCorreo())) {
            throw new IllegalArgumentException(
                    "El correo ya pertenece a otro profesor.");
        }

        profesor.setNombreCompleto(datos.getNombreCompleto());
        profesor.setCorreo(datos.getCorreo());
        profesor.setTelefono(datos.getTelefono());
        profesor.setDepartamento(datos.getDepartamento());
        profesor.setCodigoInstitucional(datos.getCodigoInstitucional());

        Profesor profesorActualizado = profesorRepository.save(profesor);

        auditoriaService.registrar(
                "ACTUALIZAR",
                "PROFESOR",
                profesorActualizado.getId(),
                "Se actualizaron los datos del profesor: "
                        + profesorActualizado.getNombreCompleto()
        );

        return profesorActualizado;
    }

    public void eliminar(Long id) {
        if (practicaRepository.existsByProfesorSupervisorId(id)) {
            throw new IllegalArgumentException(
                    "No se puede eliminar el profesor porque supervisa prÃ¡cticas profesionales.");
        }

        Profesor profesor = buscarPorId(id);

        auditoriaService.registrar(
                "ELIMINAR",
                "PROFESOR",
                profesor.getId(),
                "Se eliminÃ³ el profesor: " + profesor.getNombreCompleto()
        );

        profesorRepository.delete(profesor);
    }
}
