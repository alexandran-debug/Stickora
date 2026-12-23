package cl.gpp.practicas.controller;

import cl.gpp.practicas.model.JefeDirecto;
import cl.gpp.practicas.service.JefeDirectoService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/jefes-directos")
@PreAuthorize("hasRole('PROFESOR')")
public class JefeDirectoWebController {

    private final JefeDirectoService jefeDirectoService;

    public JefeDirectoWebController(JefeDirectoService jefeDirectoService) {
        this.jefeDirectoService = jefeDirectoService;
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("jefe", new JefeDirecto());
        model.addAttribute("modo", "nuevo");
        return "admin-jefe-form";
    }

    @PostMapping("/guardar")
    public String guardar(
            @Valid @ModelAttribute("jefe") JefeDirecto jefe,
            BindingResult resultado,
            Model model,
            RedirectAttributes redirect) {

        if (resultado.hasErrors()) {
            model.addAttribute("modo", "nuevo");
            return "admin-jefe-form";
        }

        try {
            jefeDirectoService.guardar(jefe);
            redirect.addFlashAttribute("mensaje",
                    "Jefe directo registrado correctamente.");
            return "redirect:/admin/jefes-directos";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("modo", "nuevo");
            model.addAttribute("error", ex.getMessage());
            return "admin-jefe-form";
        }
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("jefe", jefeDirectoService.buscarPorId(id));
        model.addAttribute("modo", "editar");
        return "admin-jefe-form";
    }

    @PostMapping("/{id}/actualizar")
    public String actualizar(
            @PathVariable Long id,
            @Valid @ModelAttribute("jefe") JefeDirecto jefe,
            BindingResult resultado,
            Model model,
            RedirectAttributes redirect) {

        if (resultado.hasErrors()) {
            model.addAttribute("modo", "editar");
            return "admin-jefe-form";
        }

        try {
            jefeDirectoService.actualizar(id, jefe);
            redirect.addFlashAttribute("mensaje",
                    "Jefe directo actualizado correctamente.");
            return "redirect:/admin/jefes-directos";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("modo", "editar");
            model.addAttribute("error", ex.getMessage());
            return "admin-jefe-form";
        }
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(
            @PathVariable Long id,
            RedirectAttributes redirect) {

        try {
            jefeDirectoService.eliminar(id);
            redirect.addFlashAttribute("mensaje",
                    "Jefe directo eliminado correctamente.");
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }

        return "redirect:/admin/jefes-directos";
    }
}