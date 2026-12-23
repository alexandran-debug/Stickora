package cl.gpp.practicas.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import cl.gpp.practicas.model.JefeDirecto;

/**
 * Acceso a datos y operaciones CRUD de jefes directos.
 */
@Repository
public interface JefeDirectoRepository extends JpaRepository<JefeDirecto, Long> {

    boolean existsByCorreo(String correo);
}
