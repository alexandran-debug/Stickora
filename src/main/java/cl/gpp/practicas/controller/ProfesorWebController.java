package cl.gpp.practicas.controller;

import cl.gpp.practicas.model.Profesor;
import cl.gpp.practicas.service.ProfesorService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/profesores")
@PreAuthorize("hasRole('PROFESOR')")
public class ProfesorWebController {

    private final ProfesorService profesorService;

    public ProfesorWebController(ProfesorService profesorService) {
        this.profesorService = profesorService;
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("profesor", new Profesor());
        model.addAttribute("modo", "nuevo");
        return "admin-profesor-form";
    }

    @PostMapping("/guardar")
    public String guardar(
            @Valid @ModelAttribute("profesor") Profesor profesor,
            BindingResult resultado,
            Model model,
            RedirectAttributes redirect) {

        if (resultado.hasErrors()) {
            model.addAttribute("modo", "nuevo");
            return "admin-profesor-form";
        }

        try {
            profesorService.guardar(profesor);
            redirect.addFlashAttribute(
                    "mensaje", "Profesor registrado correctamente.");
            return "redirect:/admin/profesores";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("modo", "nuevo");
            model.addAttribute("error", ex.getMessage());
            return "admin-profesor-form";
        }
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("profesor", profesorService.buscarPorId(id));
        model.addAttribute("modo", "editar");
        return "admin-profesor-form";
    }

    @PostMapping("/{id}/actualizar")
    public String actualizar(
            @PathVariable Long id,
            @Valid @ModelAttribute("profesor") Profesor profesor,
            BindingResult resultado,
            Model model,
            RedirectAttributes redirect) {

        if (resultado.hasErrors()) {
            model.addAttribute("modo", "editar");
            return "admin-profesor-form";
        }

        try {
            profesorService.actualizar(id, profesor);
            redirect.addFlashAttribute(
                    "mensaje", "Profesor actualizado correctamente.");
            return "redirect:/admin/profesores";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("modo", "editar");
            model.addAttribute("error", ex.getMessage());
            return "admin-profesor-form";
        }
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(
            @PathVariable Long id,
            RedirectAttributes redirect) {

        try {
            profesorService.eliminar(id);
            redirect.addFlashAttribute(
                    "mensaje", "Profesor eliminado correctamente.");
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }

        return "redirect:/admin/profesores";
    }
}