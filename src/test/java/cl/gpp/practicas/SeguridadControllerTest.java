package cl.gpp.practicas;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SeguridadControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void loginDebeSerPublico() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk());
    }

    @Test
    void usuarioSinAutenticarNoPuedeListarEstudiantes()
            throws Exception {
        mockMvc.perform(get("/api/practicas/estudiantes"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    @WithMockUser(username = "estudiante@gpp.cl", roles = "ESTUDIANTE")
    void estudianteNoPuedeListarTodosLosEstudiantes()
            throws Exception {
        mockMvc.perform(get("/api/practicas/estudiantes"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "profesor@gpp.cl", roles = "PROFESOR")
    void profesorNoPuedeConsultarPerfilPropioDeEstudiante()
            throws Exception {
        mockMvc.perform(get("/api/practicas/estudiantes/me"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "estudiante@gpp.cl", roles = "ESTUDIANTE")
    void estudianteNoPuedeListarTodasLasPracticas()
            throws Exception {
        mockMvc.perform(get("/api/practicas"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "profesor@gpp.cl", roles = "PROFESOR")
    void practicaInexistenteDebeResponder404() throws Exception {
        mockMvc.perform(get("/api/practicas/999999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "estudiante@gpp.cl", roles = "ESTUDIANTE")
    void estudianteNoPuedeListarEmpresas() throws Exception {
        mockMvc.perform(get("/api/practicas/empresas"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "estudiante@gpp.cl", roles = "ESTUDIANTE")
    void estudianteNoPuedeListarJefesDirectos() throws Exception {
        mockMvc.perform(get("/api/practicas/jefes-directos"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "profesor@gpp.cl", roles = "PROFESOR")
    void profesorPuedeListarEmpresas() throws Exception {
        mockMvc.perform(get("/api/practicas/empresas"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "profesor@gpp.cl", roles = "PROFESOR")
    void profesorPuedeListarJefesDirectos() throws Exception {
        mockMvc.perform(get("/api/practicas/jefes-directos"))
                .andExpect(status().isOk());
    }

    // Acceso al panel general.

    @Test
    void usuarioSinAutenticarNoPuedeEntrarAlPanel()
            throws Exception {
        mockMvc.perform(get("/panel"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    @WithMockUser(username = "estudiante@gpp.cl", roles = "ESTUDIANTE")
    void estudiantePuedeEntrarAlPanel() throws Exception {
        mockMvc.perform(get("/panel"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "profesor@gpp.cl", roles = "PROFESOR")
    void profesorPuedeEntrarAlPanel() throws Exception {
        mockMvc.perform(get("/panel"))
                .andExpect(status().isOk());
    }

    // Protección de las rutas administrativas.

    @Test
    void usuarioSinAutenticarNoPuedeEntrarAAdministracion()
            throws Exception {
        mockMvc.perform(get("/admin"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    @WithMockUser(username = "estudiante@gpp.cl", roles = "ESTUDIANTE")
    void estudianteNoPuedeEntrarAlPanelAdministrativo()
            throws Exception {
        mockMvc.perform(get("/admin"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "profesor@gpp.cl", roles = "PROFESOR")
    void profesorPuedeEntrarAlPanelAdministrativo()
            throws Exception {
        mockMvc.perform(get("/admin"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "estudiante@gpp.cl", roles = "ESTUDIANTE")
    void estudianteNoPuedeEntrarAlListadoAdministrativoDeEstudiantes()
            throws Exception {
        mockMvc.perform(get("/admin/estudiantes"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "estudiante@gpp.cl", roles = "ESTUDIANTE")
    void estudianteNoPuedeEntrarAlListadoAdministrativoDeProfesores()
            throws Exception {
        mockMvc.perform(get("/admin/profesores"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "estudiante@gpp.cl", roles = "ESTUDIANTE")
    void estudianteNoPuedeEntrarAlListadoAdministrativoDeEmpresas()
            throws Exception {
        mockMvc.perform(get("/admin/empresas"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "estudiante@gpp.cl", roles = "ESTUDIANTE")
    void estudianteNoPuedeEntrarAlListadoAdministrativoDeJefes()
            throws Exception {
        mockMvc.perform(get("/admin/jefes-directos"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "estudiante@gpp.cl", roles = "ESTUDIANTE")
    void estudianteNoPuedeEntrarAlListadoAdministrativoDePracticas()
            throws Exception {
        mockMvc.perform(get("/admin/practicas"))
                .andExpect(status().isForbidden());
    }

    // Protección de las rutas exclusivas del estudiante.

    @Test
    void usuarioSinAutenticarNoPuedeEntrarAMisPracticas()
            throws Exception {
        mockMvc.perform(get("/estudiante/practicas"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    @WithMockUser(username = "profesor@gpp.cl", roles = "PROFESOR")
    void profesorNoPuedeEntrarAMisPracticas()
            throws Exception {
        mockMvc.perform(get("/estudiante/practicas"))
                .andExpect(status().isForbidden());
    }
}