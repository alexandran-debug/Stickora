package cl.gpp.practicas;

import java.util.List;
import java.util.Optional;
import java.time.LocalDate;

import cl.gpp.practicas.audit.AuditoriaService;
import cl.gpp.practicas.model.*;
import cl.gpp.practicas.repository.*;
import cl.gpp.practicas.service.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServiciosCrudTest {

    @Mock
    private EstudianteRepository estudianteRepository;

    @Mock
    private ProfesorRepository profesorRepository;

    @Mock
    private PracticaProfesionalRepository practicaRepository;

    @Mock
    private AuditoriaService auditoriaService;

    @InjectMocks
    private EstudianteService estudianteService;

    @InjectMocks
    private ProfesorService profesorService;

    @InjectMocks
    private PracticaProfesionalService practicaService;

    @Test
    void estudiantePuedeRegistrarse() {
        Estudiante estudiante = new Estudiante(
                "Ana Pérez", "ana@correo.cl", "912345678",
                "Programación", "EST001"
        );

        when(estudianteRepository.existsByMatricula("EST001")).thenReturn(false);
        when(estudianteRepository.existsByCorreo("ana@correo.cl")).thenReturn(false);
        when(estudianteRepository.save(estudiante)).thenReturn(estudiante);

        Estudiante resultado = estudianteService.guardar(estudiante);

        assertNotNull(resultado);
        assertEquals("EST001", resultado.getMatricula());
        verify(estudianteRepository).save(estudiante);
    }

    @Test
    void estudianteNoPuedeRegistrarseConMatriculaDuplicada() {
        Estudiante estudiante = new Estudiante(
                "Ana Pérez", "ana@correo.cl", "912345678",
                "Programación", "EST001"
        );

        when(estudianteRepository.existsByMatricula("EST001")).thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> estudianteService.guardar(estudiante)
        );

        verify(estudianteRepository, never()).save(any());
    }

    @Test
    void estudianteConPracticasNoPuedeSerEliminado() {
        when(practicaRepository.existsByEstudianteId(1L)).thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> estudianteService.eliminar(1L)
        );

        verify(estudianteRepository, never()).delete(any());
    }

    @Test
    void profesorPuedeRegistrarse() {
        Profesor profesor = new Profesor(
                "Carlos Soto", "carlos@correo.cl", "987654321",
                "Informática", "PROF001"
        );

        when(profesorRepository.existsByCodigoInstitucional("PROF001")).thenReturn(false);
        when(profesorRepository.existsByCorreo("carlos@correo.cl")).thenReturn(false);
        when(profesorRepository.save(profesor)).thenReturn(profesor);

        Profesor resultado = profesorService.guardar(profesor);

        assertNotNull(resultado);
        assertEquals("PROF001", resultado.getCodigoInstitucional());
        verify(profesorRepository).save(profesor);
    }

    @Test
    void practicaNoPuedeTenerFechaTerminoAnteriorAlInicio() {
        PracticaProfesional practica = new PracticaProfesional();
        practica.setFechaInicio(LocalDate.of(2026, 10, 1));
        practica.setFechaTermino(LocalDate.of(2026, 9, 1));

        assertThrows(
                IllegalArgumentException.class,
                () -> practicaService.guardar(practica)
        );

        verify(practicaRepository, never()).save(any());
    }

    @Test
    void practicaValidaPuedeGuardarseYGenerarAuditoria() {
        Estudiante estudiante = new Estudiante(
                "Ana Pérez", "ana@correo.cl", "912345678",
                "Programación", "EST001"
        );

        Profesor profesor = new Profesor(
                "Carlos Soto", "carlos@correo.cl", "987654321",
                "Informática", "PROF001"
        );

        Empresa empresa = new Empresa(
                "Empresa de Prueba", "Santiago",
                "223456789", "Empresa para pruebas"
        );

        JefeDirecto jefe = new JefeDirecto(
                "Pedro Díaz", "Supervisor",
                "pedro@empresa.cl", "912345678"
        );

        PracticaProfesional practica = new PracticaProfesional();
        practica.setFechaInicio(LocalDate.of(2026, 10, 1));
        practica.setFechaTermino(LocalDate.of(2026, 12, 1));
        practica.setDescripcionActividades("Desarrollo de software");
        practica.setEstado(EstadoPractica.PENDIENTE);
        practica.setEstudiante(estudiante);
        practica.setProfesorSupervisor(profesor);
        practica.setEmpresa(empresa);
        practica.setJefeDirecto(jefe);

        when(practicaRepository.save(practica)).thenReturn(practica);

        PracticaProfesional resultado = practicaService.guardar(practica);

        assertNotNull(resultado);
        assertEquals(estudiante, resultado.getEstudiante());
        verify(practicaRepository).save(practica);
        verify(auditoriaService).registrar(
                eq("CREAR"),
                eq("PracticaProfesional"),
                isNull(),
                anyString()
        );
    }

    @Test
    void estudiantePuedeConsultarTodos() {
        Estudiante estudiante = new Estudiante(
                "Ana Pérez", "ana@correo.cl", "912345678",
                "Programación", "EST001"
        );

        when(estudianteRepository.findAll())
                .thenReturn(List.of(estudiante));

        List<Estudiante> resultado = estudianteService.listarTodos();

        assertEquals(1, resultado.size());
        assertEquals("EST001", resultado.get(0).getMatricula());
    }

    @Test
    void estudiantePuedeConsultarPorId() {
        Estudiante estudiante = new Estudiante(
                "Ana Pérez", "ana@correo.cl", "912345678",
                "Programación", "EST001"
        );

        when(estudianteRepository.findById(1L))
                .thenReturn(Optional.of(estudiante));

        Estudiante resultado = estudianteService.buscarPorId(1L);

        assertNotNull(resultado);
        assertEquals("EST001", resultado.getMatricula());
    }

    @Test
    void estudiantePuedeActualizarse() {
        Estudiante estudiante = new Estudiante(
                "Ana Pérez", "ana@correo.cl", "912345678",
                "Programación", "EST001"
        );

        Estudiante datos = new Estudiante(
                "Ana Pérez Actualizada", "ana@correo.cl", "998877665",
                "Informática", "EST001"
        );

        when(estudianteRepository.findById(1L))
                .thenReturn(Optional.of(estudiante));
        when(estudianteRepository.save(estudiante))
                .thenReturn(estudiante);

        Estudiante resultado = estudianteService.actualizar(1L, datos);

        assertEquals("Ana Pérez Actualizada", resultado.getNombreCompleto());
        assertEquals("Informática", resultado.getCarrera());
        assertEquals("998877665", resultado.getTelefono());
        verify(estudianteRepository).save(estudiante);
    }

    @Test
    void estudiantePuedeEliminarseSinPracticas() {
        Estudiante estudiante = new Estudiante(
                "Ana Pérez", "ana@correo.cl", "912345678",
                "Programación", "EST001"
        );

        when(practicaRepository.existsByEstudianteId(1L))
                .thenReturn(false);
        when(estudianteRepository.findById(1L))
                .thenReturn(Optional.of(estudiante));

        estudianteService.eliminar(1L);

        verify(estudianteRepository).delete(estudiante);
    }

    @Test
    void profesorPuedeConsultarTodos() {
        Profesor profesor = new Profesor(
                "Carlos Soto", "carlos@correo.cl", "987654321",
                "Informática", "PROF001"
        );

        when(profesorRepository.findAll())
                .thenReturn(List.of(profesor));

        List<Profesor> resultado = profesorService.listarTodos();

        assertEquals(1, resultado.size());
        assertEquals("PROF001", resultado.get(0).getCodigoInstitucional());
    }

    @Test
    void profesorPuedeConsultarPorId() {
        Profesor profesor = new Profesor(
                "Carlos Soto", "carlos@correo.cl", "987654321",
                "Informática", "PROF001"
        );

        when(profesorRepository.findById(1L))
                .thenReturn(Optional.of(profesor));

        Profesor resultado = profesorService.buscarPorId(1L);

        assertNotNull(resultado);
        assertEquals("PROF001", resultado.getCodigoInstitucional());
    }

    @Test
    void profesorPuedeActualizarse() {
        Profesor profesor = new Profesor(
                "Carlos Soto", "carlos@correo.cl", "987654321",
                "Informática", "PROF001"
        );

        Profesor datos = new Profesor(
                "Carlos Soto Actualizado", "carlos@correo.cl", "998877665",
                "Desarrollo de Software", "PROF001"
        );

        when(profesorRepository.findById(1L))
                .thenReturn(Optional.of(profesor));
        when(profesorRepository.save(profesor))
                .thenReturn(profesor);

        Profesor resultado = profesorService.actualizar(1L, datos);

        assertEquals("Carlos Soto Actualizado", resultado.getNombreCompleto());
        assertEquals("Desarrollo de Software", resultado.getDepartamento());
        assertEquals("998877665", resultado.getTelefono());
        verify(profesorRepository).save(profesor);
    }

    @Test
    void profesorPuedeEliminarseSinPracticas() {
        Profesor profesor = new Profesor(
                "Carlos Soto", "carlos@correo.cl", "987654321",
                "Informática", "PROF001"
        );

        when(practicaRepository.existsByProfesorSupervisorId(1L))
                .thenReturn(false);
        when(profesorRepository.findById(1L))
                .thenReturn(Optional.of(profesor));

        profesorService.eliminar(1L);

        verify(profesorRepository).delete(profesor);
    }

    @Test
    void profesorConPracticasNoPuedeSerEliminado() {
        when(practicaRepository.existsByProfesorSupervisorId(1L))
                .thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> profesorService.eliminar(1L)
        );

        verify(profesorRepository, never()).delete(any());
    }
}
