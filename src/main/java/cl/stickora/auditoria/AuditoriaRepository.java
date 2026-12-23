package cl.stickora.auditoria;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface AuditoriaRepository extends MongoRepository<AuditoriaDocumento, String> {
}