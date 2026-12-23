package cl.gpp.practicas.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import cl.gpp.practicas.model.Profesor;

@Repository
public interface ProfesorRepository extends JpaRepository<Profesor, Long> {

    Optional<Profesor> findByCodigoInstitucional(String codigoInstitucional);

    boolean existsByCodigoInstitucional(String codigoInstitucional);

    boolean existsByCorreo(String correo);

    Optional<Profesor> findByCorreo(String correo);
}
