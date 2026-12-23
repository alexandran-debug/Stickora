package cl.gpp.practicas.audit;

import org.springframework.stereotype.Service;

@Service
public class AuditoriaService {

    private final AuditoriaRepository auditoriaRepository;

    public AuditoriaService(AuditoriaRepository auditoriaRepository) {
        this.auditoriaRepository = auditoriaRepository;
    }

    public void registrar(String accion, String entidad,
                          Long entidadId, String detalles) {


        AuditoriaDocumento auditoria = new AuditoriaDocumento(
                accion,
                entidad,
                entidadId,
                "SISTEMA",
                detalles
        );

        auditoriaRepository.save(auditoria);

    }
}
