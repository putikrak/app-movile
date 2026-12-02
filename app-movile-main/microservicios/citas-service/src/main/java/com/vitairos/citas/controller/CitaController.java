package com.vitairos.citas.controller;

import com.vitairos.citas.model.Cita;
import com.vitairos.citas.model.Profesional;
import com.vitairos.citas.service.CitaService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CitaController {

    private final CitaService service;

    public CitaController(CitaService service) {
        this.service = service;
    }

    // Profesionales
    @GetMapping("/profesionales")
    public List<Profesional> profesionales() { return service.listarProfesionales(); }

    @GetMapping("/profesionales/{id}")
    public Profesional profesional(@PathVariable Long id) { return service.obtenerProfesional(id); }

    @PostMapping("/profesionales")
    @ResponseStatus(HttpStatus.CREATED)
    public Profesional crearProfesional(@RequestBody Profesional p) { return service.crearProfesional(p); }

    // Citas
    @GetMapping("/citas")
    public List<Cita> citas() { return service.listarCitas(); }

    @GetMapping("/citas/{id}")
    public Cita cita(@PathVariable Long id) { return service.obtenerCita(id); }

    @PostMapping("/citas")
    @ResponseStatus(HttpStatus.CREATED)
    public Cita crearCita(@RequestBody Cita cita) { return service.crearCita(cita); }

    @PutMapping("/citas/{id}")
    public Cita actualizarCita(@PathVariable Long id, @RequestBody Cita cita) { return service.actualizarCita(id, cita); }

    @DeleteMapping("/citas/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarCita(@PathVariable Long id) { service.eliminarCita(id); }
}
