package cl.gpp.practicas.service;

import org.springframework.security.crypto.password.PasswordEncoder;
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
@Transactional
public class CuentaService {

    private final UsuarioRepository usuarioRepository;
    private final EstudianteRepository estudianteRepository;
    private final ProfesorRepository profesorRepository;
    private final PasswordEncoder passwordEncoder;

    public CuentaService(
            UsuarioRepository usuarioRepository,
            EstudianteRepository estudianteRepository,
            ProfesorRepository profesorRepository,
            PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.estudianteRepository = estudianteRepository;
        this.profesorRepository = profesorRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Usuario crearCuentaEstudiante(Long estudianteId, String password) {

        Estudiante estudiante = estudianteRepository.findById(estudianteId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró el estudiante."));

        validarCuenta(estudiante.getId(), estudiante.getCorreo(), password);

        Usuario usuario = new Usuario();
        usuario.setCorreo(estudiante.getCorreo());
        usuario.setPassword(passwordEncoder.encode(password));
        usuario.setRol(Rol.ESTUDIANTE);
        usuario.setPersona(estudiante);

        return usuarioRepository.save(usuario);
    }

    public Usuario crearCuentaProfesor(Long profesorId, String password) {

        Profesor profesor = profesorRepository.findById(profesorId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró el profesor."));

        validarCuenta(profesor.getId(), profesor.getCorreo(), password);

        Usuario usuario = new Usuario();
        usuario.setCorreo(profesor.getCorreo());
        usuario.setPassword(passwordEncoder.encode(password));
        usuario.setRol(Rol.PROFESOR);
        usuario.setPersona(profesor);

        return usuarioRepository.save(usuario);
    }

    private void validarCuenta(
            Long personaId,
            String correo,
            String password) {

        if (usuarioRepository.existsByCorreo(correo)) {
            throw new IllegalArgumentException(
                    "Ya existe una cuenta con ese correo.");
        }

        if (usuarioRepository.existsByPersonaId(personaId)) {
            throw new IllegalArgumentException(
                    "Esta persona ya tiene una cuenta de acceso.");
        }

        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException(
                    "La contraseña debe tener al menos 8 caracteres.");
        }
    }
}
