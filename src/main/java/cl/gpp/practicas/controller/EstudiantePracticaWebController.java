package cl.gpp.practicas.controller;

import java.util.Set;
import java.util.stream.Collectors;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import cl.gpp.practicas.model.*;
import cl.gpp.practicas.service.*;

@Controller
@RequestMapping("/estudiante/practicas")
@PreAuthorize("hasRole('ESTUDIANTE')")
public class EstudiantePracticaWebController {

    private final PracticaProfesionalService practicaService;
    private final AutorizacionService autorizacionService;
    private final ProfesorService profesorService;
    private final EmpresaService empresaService;
    private final JefeDirectoService jefeDirectoService;
    private final Validator validator;

    public EstudiantePracticaWebController(
            PracticaProfesionalService practicaService,
            AutorizacionService autorizacionService,
            ProfesorService profesorService,
            EmpresaService empresaService,
            JefeDirectoService jefeDirectoService,
            Validator validator) {
        this.practicaService = practicaService;
        this.autorizacionService = autorizacionService;
        this.profesorService = profesorService;
        this.empresaService = empresaService;
        this.jefeDirectoService = jefeDirectoService;
        this.validator = validator;
    }

    @GetMapping
    public String listar(Authentication authentication, Model model) {
        Estudiante estudiante =
                autorizacionService.obtenerEstudiante(authentication);

        model.addAttribute("estudiante", estudiante);
        model.addAttribute("practicas",
                practicaService.listarPorEstudiante(estudiante.getId()));

        return "estudiante-practicas";
    }

    @GetMapping("/nueva")
    public String nueva(Model model) {
        model.addAttribute("practica", new PracticaProfesional());
        cargarListas(model);
        return "estudiante-practica-form";
    }

    @PostMapping("/guardar")
    public String guardar(
            @ModelAttribute("practica") PracticaProfesional practica,
            @RequestParam Long profesorId,
            @RequestParam Long empresaId,
            @RequestParam Long jefeDirectoId,
            Authentication authentication,
            Model model,
            RedirectAttributes redirect) {

        try {
            Estudiante estudiante =
                    autorizacionService.obtenerEstudiante(authentication);

            practica.setEstudiante(estudiante);
            practica.setProfesorSupervisor(
                    profesorService.buscarPorId(profesorId));
            practica.setEmpresa(empresaService.buscarPorId(empresaId));
            practica.setJefeDirecto(
                    jefeDirectoService.buscarPorId(jefeDirectoId));

            // El estudiante no puede elegir ni modificar el estado inicial.
            practica.setEstado(EstadoPractica.PENDIENTE);

            Set<ConstraintViolation<PracticaProfesional>> errores =
                    validator.validate(practica);

            if (!errores.isEmpty()) {
                model.addAttribute("error", errores.stream()
                        .map(ConstraintViolation::getMessage)
                        .collect(Collectors.joining(". ")));
                cargarListas(model);
                return "estudiante-practica-form";
            }

            practicaService.guardar(practica);
            redirect.addFlashAttribute(
                    "mensaje", "Tu práctica fue registrada correctamente.");
            return "redirect:/estudiante/practicas";

        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            cargarListas(model);
            return "estudiante-practica-form";
        }
    }

    private void cargarListas(Model model) {
        model.addAttribute("profesores", profesorService.listarTodos());
        model.addAttribute("empresas", empresaService.listarTodas());
        model.addAttribute("jefes", jefeDirectoService.listarTodos());
    }
}