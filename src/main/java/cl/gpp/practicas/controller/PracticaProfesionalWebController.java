package cl.gpp.practicas.controller;

import cl.gpp.practicas.model.*;
import cl.gpp.practicas.service.*;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/practicas")
@PreAuthorize("hasRole('PROFESOR')")
public class PracticaProfesionalWebController {

    private final PracticaProfesionalService practicaService;
    private final EstudianteService estudianteService;
    private final ProfesorService profesorService;
    private final EmpresaService empresaService;
    private final JefeDirectoService jefeService;

    public PracticaProfesionalWebController(
            PracticaProfesionalService practicaService,
            EstudianteService estudianteService,
            ProfesorService profesorService,
            EmpresaService empresaService,
            JefeDirectoService jefeService) {
        this.practicaService = practicaService;
        this.estudianteService = estudianteService;
        this.profesorService = profesorService;
        this.empresaService = empresaService;
        this.jefeService = jefeService;
    }

    private void cargarListas(Model model) {
        model.addAttribute("estudiantes", estudianteService.listarTodos());
        model.addAttribute("profesores", profesorService.listarTodos());
        model.addAttribute("empresas", empresaService.listarTodas());
        model.addAttribute("jefes", jefeService.listarTodos());
        model.addAttribute("estados", EstadoPractica.values());
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("practicas", practicaService.listarTodas());
        return "admin-practicas";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("practica", new PracticaProfesional());
        model.addAttribute("modo", "nuevo");
        cargarListas(model);
        return "admin-practica-form";
    }

    @PostMapping("/guardar")
    public String guardar(
            @Valid @ModelAttribute("practica") PracticaProfesional practica,
            BindingResult resultado,
            Model model,
            RedirectAttributes redirect) {

        if (resultado.hasErrors()) {
            model.addAttribute("modo", "nuevo");
            cargarListas(model);
            return "admin-practica-form";
        }

        try {
            practicaService.guardar(practica);
            redirect.addFlashAttribute("mensaje",
                    "Práctica profesional registrada correctamente.");
            return "redirect:/admin/practicas";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("modo", "nuevo");
            model.addAttribute("error", ex.getMessage());
            cargarListas(model);
            return "admin-practica-form";
        }
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("practica", practicaService.buscarPorId(id));
        model.addAttribute("modo", "editar");
        cargarListas(model);
        return "admin-practica-form";
    }

    @PostMapping("/{id}/actualizar")
    public String actualizar(
            @PathVariable Long id,
            @Valid @ModelAttribute("practica") PracticaProfesional practica,
            BindingResult resultado,
            Model model,
            RedirectAttributes redirect) {

        if (resultado.hasErrors()) {
            model.addAttribute("modo", "editar");
            cargarListas(model);
            return "admin-practica-form";
        }

        try {
            practicaService.actualizar(id, practica);
            redirect.addFlashAttribute("mensaje",
                    "Práctica profesional actualizada correctamente.");
            return "redirect:/admin/practicas";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("modo", "editar");
            model.addAttribute("error", ex.getMessage());
            cargarListas(model);
            return "admin-practica-form";
        }
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(
            @PathVariable Long id,
            RedirectAttributes redirect) {
        try {
            practicaService.eliminar(id);
            redirect.addFlashAttribute("mensaje",
                    "Práctica profesional eliminada correctamente.");
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/practicas";
    }
}