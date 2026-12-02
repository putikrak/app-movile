package com.vitairos.citas.service;

import com.vitairos.citas.model.Cita;
import com.vitairos.citas.model.Profesional;
import com.vitairos.citas.repository.CitaRepository;
import com.vitairos.citas.repository.ProfesionalRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class CitaService {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final CitaRepository citas;
    private final ProfesionalRepository profesionales;

    public CitaService(CitaRepository citas, ProfesionalRepository profesionales) {
        this.citas = citas;
        this.profesionales = profesionales;
    }

    // ---- Profesionales (solo lectura + alta) ----
    public List<Profesional> listarProfesionales() { return profesionales.findAll(); }

    public Profesional obtenerProfesional(Long id) {
        return profesionales.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Profesional no encontrado: " + id));
    }

    public Profesional crearProfesional(Profesional p) {
        if (p.getNombre() == null || p.getNombre().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "nombre es obligatorio");
        }
        p.setId(null);
        return profesionales.save(p);
    }

    // ---- Citas (CRUD) ----
    public List<Cita> listarCitas() { return citas.findAllByOrderByIdDesc(); }

    public Cita obtenerCita(Long id) {
        return citas.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Cita no encontrada: " + id));
    }

    public Cita crearCita(Cita datos) {
        if (datos.getProfesionalId() == null || datos.getHorario() == null || datos.getHorario().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "profesionalId y horario son obligatorios");
        }
        Profesional prof = obtenerProfesional(datos.getProfesionalId());
        if (!prof.getHorariosDisponibles().contains(datos.getHorario())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El horario no está disponible para este profesional");
        }
        if (citas.existsByProfesionalIdAndHorarioAndEstado(prof.getId(), datos.getHorario(), Cita.AGENDADA)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ese horario ya fue tomado");
        }
        datos.setId(null);
        datos.setProfesionalNombre(prof.getNombre());
        datos.setEstado(Cita.AGENDADA);
        datos.setCreadaEn(LocalDateTime.now().format(FORMATO));
        return citas.save(datos);
    }

    /** Permite cambiar el estado (AGENDADA / CANCELADA). */
    public Cita actualizarCita(Long id, Cita cambios) {
        Cita existente = obtenerCita(id);
        String estado = cambios.getEstado();
        if (estado == null || (!estado.equals(Cita.AGENDADA) && !estado.equals(Cita.CANCELADA))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "estado debe ser AGENDADA o CANCELADA");
        }
        if (estado.equals(Cita.AGENDADA) && !Cita.AGENDADA.equals(existente.getEstado())
                && citas.existsByProfesionalIdAndHorarioAndEstado(
                        existente.getProfesionalId(), existente.getHorario(), Cita.AGENDADA)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ese horario ya fue tomado");
        }
        existente.setEstado(estado);
        return citas.save(existente);
    }

    public void eliminarCita(Long id) {
        if (!citas.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cita no encontrada: " + id);
        }
        citas.deleteById(id);
    }
}
