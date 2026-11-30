package com.vitairos.registros.controller;

import com.vitairos.registros.model.RegistroEmocional;
import com.vitairos.registros.service.RegistroService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/registros")
public class RegistroController {

    private final RegistroService service;

    public RegistroController(RegistroService service) {
        this.service = service;
    }

    @GetMapping
    public List<RegistroEmocional> listar() { return service.listar(); }

    @GetMapping("/{id}")
    public RegistroEmocional obtener(@PathVariable Long id) { return service.obtener(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RegistroEmocional crear(@RequestBody RegistroEmocional registro) { return service.crear(registro); }

    @PutMapping("/{id}")
    public RegistroEmocional actualizar(@PathVariable Long id, @RequestBody RegistroEmocional registro) {
        return service.actualizar(id, registro);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) { service.eliminar(id); }
}
