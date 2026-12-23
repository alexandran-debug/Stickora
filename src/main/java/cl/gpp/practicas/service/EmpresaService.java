package cl.gpp.practicas.service;


import jakarta.persistence.EntityNotFoundException;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.gpp.practicas.audit.AuditoriaService;
import cl.gpp.practicas.model.Empresa;
import cl.gpp.practicas.repository.EmpresaRepository;
import cl.gpp.practicas.repository.PracticaProfesionalRepository;

/**
 * Gestiona las operaciones de empresas colaboradoras.
 */
@Service
@Transactional
public class EmpresaService {

    private final EmpresaRepository empresaRepository;
    private final PracticaProfesionalRepository practicaRepository;
    private final AuditoriaService auditoriaService;

    public EmpresaService(
            EmpresaRepository empresaRepository,
            PracticaProfesionalRepository practicaRepository,
            AuditoriaService auditoriaService) {
        this.empresaRepository = empresaRepository;
        this.practicaRepository = practicaRepository;
        this.auditoriaService = auditoriaService;
    }

    public Empresa guardar(Empresa empresa) {
        if (empresaRepository.existsByNombreIgnoreCase(empresa.getNombre())) {
            throw new IllegalArgumentException(
                    "La empresa ya se encuentra registrada.");
        }

        Empresa empresaGuardada = empresaRepository.save(empresa);

        auditoriaService.registrar(
                "CREAR",
                "EMPRESA",
                empresaGuardada.getId(),
                "Se registrÃ³ la empresa: " + empresaGuardada.getNombre()
        );

        return empresaGuardada;
    }

    @Transactional(readOnly = true)
    public List<Empresa> listarTodas() {
        return empresaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Empresa buscarPorId(Long id) {
        return empresaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "No se encontrÃ³ la empresa con ID: " + id));
    }

    public Empresa actualizar(Long id, Empresa datos) {
        Empresa empresa = buscarPorId(id);

        if (!empresa.getNombre().equalsIgnoreCase(datos.getNombre())
                && empresaRepository.existsByNombreIgnoreCase(datos.getNombre())) {
            throw new IllegalArgumentException(
                    "Ya existe otra empresa con ese nombre.");
        }

        empresa.setNombre(datos.getNombre());
        empresa.setDireccion(datos.getDireccion());
        empresa.setTelefono(datos.getTelefono());
        empresa.setDetalles(datos.getDetalles());

        Empresa empresaActualizada = empresaRepository.save(empresa);

        auditoriaService.registrar(
                "ACTUALIZAR",
                "EMPRESA",
                empresaActualizada.getId(),
                "Se actualizaron los datos de la empresa: "
                        + empresaActualizada.getNombre()
        );

        return empresaActualizada;
    }

    public void eliminar(Long id) {
        if (practicaRepository.existsByEmpresaId(id)) {
            throw new IllegalArgumentException(
                    "No se puede eliminar la empresa porque estÃ¡ asociada a prÃ¡cticas profesionales.");
        }

        Empresa empresa = buscarPorId(id);

        auditoriaService.registrar(
                "ELIMINAR",
                "EMPRESA",
                empresa.getId(),
                "Se eliminÃ³ la empresa: " + empresa.getNombre()
        );

        empresaRepository.delete(empresa);
    }
}
