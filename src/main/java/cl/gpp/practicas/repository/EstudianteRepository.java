package cl.gpp.practicas.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import cl.gpp.practicas.model.Estudiante;

/**
 * Acceso a datos y operaciones CRUD de estudiantes.
 */
@Repository
public interface EstudianteRepository extends JpaRepository<Estudiante, Long> {

    Optional<Estudiante> findByMatricula(String matricula);

    boolean existsByMatricula(String matricula);

    boolean existsByCorreo(String correo);
}
