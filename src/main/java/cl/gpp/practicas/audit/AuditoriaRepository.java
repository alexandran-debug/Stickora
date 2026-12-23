package cl.gpp.practicas.audit;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface AuditoriaRepository
        extends MongoRepository<AuditoriaDocumento, String> {

    List<AuditoriaDocumento> findByEntidad(String entidad);

    List<AuditoriaDocumento> findByAccion(String accion);
}
