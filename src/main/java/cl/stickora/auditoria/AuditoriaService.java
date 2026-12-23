package cl.stickora.auditoria;

import org.springframework.stereotype.Service;
import java.time.Instant;

@Service
public class AuditoriaService {

    private final AuditoriaRepository repository;

    public AuditoriaService(AuditoriaRepository repository) {
        this.repository = repository;
    }

    public void registrar(String accion, String entidad, Long entidadId, String detalle) {
        AuditoriaDocumento documento = new AuditoriaDocumento(
            accion, entidad, entidadId, "SISTEMA", detalle, Instant.now()
        );
        repository.save(documento);
    }
}