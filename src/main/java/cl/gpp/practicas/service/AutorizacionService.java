package cl.gpp.practicas.service;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.gpp.practicas.model.Estudiante;
import cl.gpp.practicas.model.Profesor;
import cl.gpp.practicas.model.Rol;
import cl.gpp.practicas.model.Usuario;
import cl.gpp.practicas.repository.EstudianteRepository;
import cl.gpp.practicas.repository.ProfesorRepository;
import cl.gpp.practicas.repository.UsuarioRepository;

@Service
@Transactional(readOnly = true)
public class AutorizacionService {

    private final UsuarioRepository usuarioRepository;
    private final EstudianteRepository estudianteRepository;
    private final ProfesorRepository profesorRepository;

    public AutorizacionService(
            UsuarioRepository usuarioRepository,
            EstudianteRepository estudianteRepository,
            ProfesorRepository profesorRepository) {
        this.usuarioRepository = usuarioRepository;
        this.estudianteRepository = estudianteRepository;
        this.profesorRepository = profesorRepository;
    }

    public Usuario obtenerUsuario(Authentication authentication) {
        return usuarioRepository.findByCorreo(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró la cuenta del usuario autenticado."));
    }

    public Estudiante obtenerEstudiante(Authentication authentication) {
        Usuario usuario = obtenerUsuario(authentication);

        if (usuario.getRol() != Rol.ESTUDIANTE) {
            throw new IllegalArgumentException(
                    "La cuenta no está asociada a un estudiante.");
        }

        return estudianteRepository.findById(usuario.getPersona().getId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró el perfil del estudiante."));
    }

    public Profesor obtenerProfesor(Authentication authentication) {
        Usuario usuario = obtenerUsuario(authentication);

        if (usuario.getRol() != Rol.PROFESOR) {
            throw new IllegalArgumentException(
                    "La cuenta no está asociada a un profesor.");
        }

        return profesorRepository.findById(usuario.getPersona().getId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró el perfil del profesor."));
    }
}