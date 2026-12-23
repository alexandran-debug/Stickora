package cl.gpp.practicas.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import cl.gpp.practicas.model.Profesor;
import cl.gpp.practicas.repository.ProfesorRepository;
import cl.gpp.practicas.repository.UsuarioRepository;
import cl.gpp.practicas.service.CuentaService;

@Configuration
@ConditionalOnProperty(
        name = "gpp.admin.bootstrap.enabled",
        havingValue = "true")
public class ProfesorInicialConfig {

    @Value("${GPP_ADMIN_NOMBRE:}")
    private String nombre;

    @Value("${GPP_ADMIN_CORREO:}")
    private String correo;

    @Value("${GPP_ADMIN_TELEFONO:}")
    private String telefono;

    @Value("${GPP_ADMIN_DEPARTAMENTO:}")
    private String departamento;

    @Value("${GPP_ADMIN_CODIGO:}")
    private String codigo;

    @Value("${GPP_ADMIN_PASSWORD:}")
    private String password;

    @Bean
    ApplicationRunner crearProfesorInicial(
            ProfesorRepository profesorRepository,
            UsuarioRepository usuarioRepository,
            CuentaService cuentaService) {

        return args -> {
            if (correo.isBlank() || nombre.isBlank()
                    || departamento.isBlank() || codigo.isBlank()
                    || password.length() < 8) {
                throw new IllegalStateException(
                        "Faltan datos para crear la cuenta inicial de GPP.");
            }

            if (usuarioRepository.existsByCorreo(correo)) {
                return;
            }

            Profesor profesor = profesorRepository.findByCorreo(correo)
                    .orElseGet(Profesor::new);

            profesor.setNombreCompleto(nombre);
            profesor.setCorreo(correo);
            profesor.setTelefono(telefono);
            profesor.setDepartamento(departamento);
            profesor.setCodigoInstitucional(codigo);

            profesor = profesorRepository.save(profesor);

            cuentaService.crearCuentaProfesor(
                    profesor.getId(), password);
        };
    }
}
