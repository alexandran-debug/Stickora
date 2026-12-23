package cl.gpp.practicas.controller;

import cl.gpp.practicas.model.Estudiante;
import cl.gpp.practicas.service.EstudianteService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/estudiantes")
@PreAuthorize("hasRole('PROFESOR')")
public class EstudianteWebController {

    private final EstudianteService estudianteService;

    public EstudianteWebController(EstudianteService estudianteService) {
        this.estudianteService = estudianteService;
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("estudiante", new Estudiante());
        model.addAttribute("modo", "nuevo");
        return "admin-estudiante-form";
    }

    @PostMapping("/guardar")
    public String guardar(
            @Valid @ModelAttribute("estudiante") Estudiante estudiante,
            BindingResult resultado,
            Model model,
            RedirectAttributes redirect) {

        if (resultado.hasErrors()) {
            model.addAttribute("modo", "nuevo");
            return "admin-estudiante-form";
        }

        try {
            estudianteService.guardar(estudiante);
            redirect.addFlashAttribute("mensaje", "Estudiante registrado correctamente.");
            return "redirect:/admin/estudiantes";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("modo", "nuevo");
            model.addAttribute("error", ex.getMessage());
            return "admin-estudiante-form";
        }
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("estudiante", estudianteService.buscarPorId(id));
        model.addAttribute("modo", "editar");
        return "admin-estudiante-form";
    }

    @PostMapping("/{id}/actualizar")
    public String actualizar(
            @PathVariable Long id,
            @Valid @ModelAttribute("estudiante") Estudiante estudiante,
            BindingResult resultado,
            Model model,
            RedirectAttributes redirect) {

        if (resultado.hasErrors()) {
            model.addAttribute("modo", "editar");
            return "admin-estudiante-form";
        }

        try {
            estudianteService.actualizar(id, estudiante);
            redirect.addFlashAttribute("mensaje", "Estudiante actualizado correctamente.");
            return "redirect:/admin/estudiantes";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("modo", "editar");
            model.addAttribute("error", ex.getMessage());
            return "admin-estudiante-form";
        }
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(
            @PathVariable Long id,
            RedirectAttributes redirect) {

        try {
            estudianteService.eliminar(id);
            redirect.addFlashAttribute("mensaje", "Estudiante eliminado correctamente.");
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }

        return "redirect:/admin/estudiantes";
    }
}
