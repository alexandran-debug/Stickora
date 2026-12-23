package cl.gpp.practicas.service;


import jakarta.persistence.EntityNotFoundException;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.gpp.practicas.audit.AuditoriaService;
import cl.gpp.practicas.model.JefeDirecto;
import cl.gpp.practicas.repository.JefeDirectoRepository;
import cl.gpp.practicas.repository.PracticaProfesionalRepository;

/**
 * Gestiona las operaciones de los jefes directos de las prÃ¡cticas.
 */
@Service
@Transactional
public class JefeDirectoService {

    private final JefeDirectoRepository jefeDirectoRepository;
    private final PracticaProfesionalRepository practicaRepository;
    private final AuditoriaService auditoriaService;

    public JefeDirectoService(
            JefeDirectoRepository jefeDirectoRepository,
            PracticaProfesionalRepository practicaRepository,
            AuditoriaService auditoriaService) {
        this.jefeDirectoRepository = jefeDirectoRepository;
        this.practicaRepository = practicaRepository;
        this.auditoriaService = auditoriaService;
    }

    public JefeDirecto guardar(JefeDirecto jefe) {
        if (jefeDirectoRepository.existsByCorreo(jefe.getCorreo())) {
            throw new IllegalArgumentException(
                    "Ya existe un jefe directo registrado con ese correo.");
        }

        JefeDirecto jefeGuardado = jefeDirectoRepository.save(jefe);

        auditoriaService.registrar(
                "CREAR",
                "JEFE_DIRECTO",
                jefeGuardado.getId(),
                "Se registrÃ³ el jefe directo: "
                        + jefeGuardado.getNombreCompleto()
        );

        return jefeGuardado;
    }

    @Transactional(readOnly = true)
    public List<JefeDirecto> listarTodos() {
        return jefeDirectoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public JefeDirecto buscarPorId(Long id) {
        return jefeDirectoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "No se encontrÃ³ el jefe directo con ID: " + id));
    }

    public JefeDirecto actualizar(Long id, JefeDirecto datos) {
        JefeDirecto jefe = buscarPorId(id);

        if (!jefe.getCorreo().equalsIgnoreCase(datos.getCorreo())
                && jefeDirectoRepository.existsByCorreo(datos.getCorreo())) {
            throw new IllegalArgumentException(
                    "Ya existe otro jefe directo con ese correo.");
        }

        jefe.setNombreCompleto(datos.getNombreCompleto());
        jefe.setCargo(datos.getCargo());
        jefe.setCorreo(datos.getCorreo());
        jefe.setTelefono(datos.getTelefono());

        JefeDirecto jefeActualizado = jefeDirectoRepository.save(jefe);

        auditoriaService.registrar(
                "ACTUALIZAR",
                "JEFE_DIRECTO",
                jefeActualizado.getId(),
                "Se actualizaron los datos del jefe directo: "
                        + jefeActualizado.getNombreCompleto()
        );

        return jefeActualizado;
    }

    public void eliminar(Long id) {
        if (practicaRepository.existsByJefeDirectoId(id)) {
            throw new IllegalArgumentException(
                    "No se puede eliminar el jefe directo porque estÃ¡ asociado a prÃ¡cticas profesionales.");
        }

        JefeDirecto jefe = buscarPorId(id);

        auditoriaService.registrar(
                "ELIMINAR",
                "JEFE_DIRECTO",
                jefe.getId(),
                "Se eliminÃ³ el jefe directo: " + jefe.getNombreCompleto()
        );

        jefeDirectoRepository.delete(jefe);
    }
}
