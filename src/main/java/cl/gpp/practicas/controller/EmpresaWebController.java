package cl.gpp.practicas.controller;

import cl.gpp.practicas.model.Empresa;
import cl.gpp.practicas.service.EmpresaService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/empresas")
@PreAuthorize("hasRole('PROFESOR')")
public class EmpresaWebController {

    private final EmpresaService empresaService;

    public EmpresaWebController(EmpresaService empresaService) {
        this.empresaService = empresaService;
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("empresa", new Empresa());
        model.addAttribute("modo", "nuevo");
        return "admin-empresa-form";
    }

    @PostMapping("/guardar")
    public String guardar(
            @Valid @ModelAttribute("empresa") Empresa empresa,
            BindingResult resultado,
            Model model,
            RedirectAttributes redirect) {

        if (resultado.hasErrors()) {
            model.addAttribute("modo", "nuevo");
            return "admin-empresa-form";
        }

        try {
            empresaService.guardar(empresa);
            redirect.addFlashAttribute("mensaje",
                    "Empresa registrada correctamente.");
            return "redirect:/admin/empresas";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("modo", "nuevo");
            model.addAttribute("error", ex.getMessage());
            return "admin-empresa-form";
        }
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("empresa", empresaService.buscarPorId(id));
        model.addAttribute("modo", "editar");
        return "admin-empresa-form";
    }

    @PostMapping("/{id}/actualizar")
    public String actualizar(
            @PathVariable Long id,
            @Valid @ModelAttribute("empresa") Empresa empresa,
            BindingResult resultado,
            Model model,
            RedirectAttributes redirect) {

        if (resultado.hasErrors()) {
            model.addAttribute("modo", "editar");
            return "admin-empresa-form";
        }

        try {
            empresaService.actualizar(id, empresa);
            redirect.addFlashAttribute("mensaje",
                    "Empresa actualizada correctamente.");
            return "redirect:/admin/empresas";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("modo", "editar");
            model.addAttribute("error", ex.getMessage());
            return "admin-empresa-form";
        }
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(
            @PathVariable Long id,
            RedirectAttributes redirect) {

        try {
            empresaService.eliminar(id);
            redirect.addFlashAttribute("mensaje",
                    "Empresa eliminada correctamente.");
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }

        return "redirect:/admin/empresas";
    }
}