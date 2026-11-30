package com.vitairos.citas.service;

import com.vitairos.citas.model.Cita;
import com.vitairos.citas.model.Profesional;
import com.vitairos.citas.repository.CitaRepository;
import com.vitairos.citas.repository.ProfesionalRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CitaServiceTest {

    @Mock CitaRepository citas;
    @Mock ProfesionalRepository profesionales;
    CitaService service;

    Profesional prof;

    @BeforeEach
    void setUp() {
        service = new CitaService(citas, profesionales);
        prof = new Profesional("Dra. Natalia Silva", "Psicología", "Online", List.of("Mañana 10:00 hrs", "Tarde 15:30 hrs"));
        prof.setId(1L);
    }

    private Cita pedido(String horario) {
        Cita c = new Cita();
        c.setProfesionalId(1L);
        c.setHorario(horario);
        return c;
    }

    @Test
    void crearCita_ok_quedaAgendadaConNombreDelProfesional() {
        when(profesionales.findById(1L)).thenReturn(Optional.of(prof));
        when(citas.existsByProfesionalIdAndHorarioAndEstado(1L, "Mañana 10:00 hrs", Cita.AGENDADA)).thenReturn(false);
        when(citas.save(any(Cita.class))).thenAnswer(i -> i.getArgument(0));

        Cita creada = service.crearCita(pedido("Mañana 10:00 hrs"));

        assertEquals(Cita.AGENDADA, creada.getEstado());
        assertEquals("Dra. Natalia Silva", creada.getProfesionalNombre());
        assertNotNull(creada.getCreadaEn());
    }

    @Test
    void crearCita_horarioInexistente_lanza400() {
        when(profesionales.findById(1L)).thenReturn(Optional.of(prof));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.crearCita(pedido("Noche 23:00 hrs")));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    void crearCita_horarioTomado_lanza409() {
        when(profesionales.findById(1L)).thenReturn(Optional.of(prof));
        when(citas.existsByProfesionalIdAndHorarioAndEstado(1L, "Mañana 10:00 hrs", Cita.AGENDADA)).thenReturn(true);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.crearCita(pedido("Mañana 10:00 hrs")));

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(citas, never()).save(any());
    }

    @Test
    void crearCita_profesionalInexistente_lanza404() {
        when(profesionales.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResponseStatusException.class, () -> service.crearCita(pedido("Mañana 10:00 hrs")));
    }

    @Test
    void crearCita_sinDatos_lanza400() {
        assertThrows(ResponseStatusException.class, () -> service.crearCita(new Cita()));
    }

    @Test
    void actualizarCita_cancela() {
        Cita existente = pedido("Mañana 10:00 hrs");
        existente.setId(7L);
        existente.setEstado(Cita.AGENDADA);
        when(citas.findById(7L)).thenReturn(Optional.of(existente));
        when(citas.save(any(Cita.class))).thenAnswer(i -> i.getArgument(0));

        Cita cambios = new Cita();
        cambios.setEstado(Cita.CANCELADA);

        assertEquals(Cita.CANCELADA, service.actualizarCita(7L, cambios).getEstado());
    }

    @Test
    void actualizarCita_estadoInvalido_lanza400() {
        Cita existente = pedido("Mañana 10:00 hrs");
        when(citas.findById(7L)).thenReturn(Optional.of(existente));
        Cita cambios = new Cita();
        cambios.setEstado("OTRO");

        assertThrows(ResponseStatusException.class, () -> service.actualizarCita(7L, cambios));
    }

    @Test
    void eliminarCita_existente_borra() {
        when(citas.existsById(3L)).thenReturn(true);
        service.eliminarCita(3L);
        verify(citas).deleteById(3L);
    }

    @Test
    void eliminarCita_inexistente_lanza404() {
        when(citas.existsById(3L)).thenReturn(false);
        assertThrows(ResponseStatusException.class, () -> service.eliminarCita(3L));
    }

    @Test
    void crearProfesional_sinNombre_lanza400() {
        assertThrows(ResponseStatusException.class, () -> service.crearProfesional(new Profesional()));
    }
}
