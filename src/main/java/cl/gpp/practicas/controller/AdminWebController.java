package cl.gpp.practicas.controller;

import cl.gpp.practicas.service.EmpresaService;
import cl.gpp.practicas.service.EstudianteService;
import cl.gpp.practicas.service.JefeDirectoService;
import cl.gpp.practicas.service.PracticaProfesionalService;
import cl.gpp.practicas.service.ProfesorService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('PROFESOR')")
public class AdminWebController {

    private final EstudianteService estudianteService;
    private final ProfesorService profesorService;
    private final EmpresaService empresaService;
    private final JefeDirectoService jefeDirectoService;
    private final PracticaProfesionalService practicaService;

    public AdminWebController(
            EstudianteService estudianteService,
            ProfesorService profesorService,
            EmpresaService empresaService,
            JefeDirectoService jefeDirectoService,
            PracticaProfesionalService practicaService) {
        this.estudianteService = estudianteService;
        this.profesorService = profesorService;
        this.empresaService = empresaService;
        this.jefeDirectoService = jefeDirectoService;
        this.practicaService = practicaService;
    }

    @GetMapping
    public String mostrarPanel() {
        return "admin-panel";
    }

    @GetMapping("/estudiantes")
    public String listarEstudiantes(Model model) {
        model.addAttribute("titulo", "Estudiantes");
        model.addAttribute("tipo", "estudiantes");
        model.addAttribute("registros", estudianteService.listarTodos());
        return "admin-estudiantes";
    }

    @GetMapping("/profesores")
    public String listarProfesores(Model model) {
        model.addAttribute("titulo", "Profesores");
        model.addAttribute("tipo", "profesores");
        model.addAttribute("registros", profesorService.listarTodos());
        return "admin-profesores";
    }

    @GetMapping("/empresas")
    public String listarEmpresas(Model model) {
        model.addAttribute("titulo", "Empresas");
        model.addAttribute("tipo", "empresas");
        model.addAttribute("registros", empresaService.listarTodas());
        return "admin-empresas";
    }

    @GetMapping("/jefes-directos")
    public String listarJefes(Model model) {
        model.addAttribute("titulo", "Jefes directos");
        model.addAttribute("tipo", "jefes");
        model.addAttribute("registros", jefeDirectoService.listarTodos());
        return "admin-jefes-directos";
    }

}
