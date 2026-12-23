package cl.gpp.practicas.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    @GetMapping("/login")
    public String mostrarLogin() {
        return "login";
    }

    @GetMapping("/panel")
    public String mostrarPanel(Authentication authentication, Model model) {

        boolean esEstudiante = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ESTUDIANTE"));

        boolean esProfesor = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_PROFESOR"));

        model.addAttribute("correo", authentication.getName());
        model.addAttribute("esEstudiante", esEstudiante);
        model.addAttribute("esProfesor", esProfesor);
        model.addAttribute("tipoUsuario",
                esProfesor ? "Profesor / Administrador" : "Estudiante");

        return "panel";
    }
}
