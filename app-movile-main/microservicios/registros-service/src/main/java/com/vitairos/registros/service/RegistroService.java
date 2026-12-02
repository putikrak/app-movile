package com.vitairos.registros.service;

import com.vitairos.registros.model.RegistroEmocional;
import com.vitairos.registros.repository.RegistroRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class RegistroService {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final RegistroRepository repository;

    public RegistroService(RegistroRepository repository) {
        this.repository = repository;
    }

    public List<RegistroEmocional> listar() {
        return repository.findAllByOrderByIdDesc();
    }

    public RegistroEmocional obtener(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Registro no encontrado: " + id));
    }

    public RegistroEmocional crear(RegistroEmocional datos) {
        validar(datos);
        datos.setId(null); // el id lo genera la BD
        if (datos.getFechaHora() == null || datos.getFechaHora().isBlank()) {
            datos.setFechaHora(LocalDateTime.now().format(FORMATO));
        }
        if (datos.getNota() == null) {
            datos.setNota("");
        }
        return repository.save(datos);
    }

    public RegistroEmocional actualizar(Long id, RegistroEmocional datos) {
        validar(datos);
        RegistroEmocional existente = obtener(id);
        existente.setNivelAnimo(datos.getNivelAnimo());
        existente.setEtiquetaAnimo(datos.getEtiquetaAnimo());
        existente.setCategoria(datos.getCategoria());
        existente.setNota(datos.getNota() == null ? "" : datos.getNota());
        return repository.save(existente);
    }

    public void eliminar(Long id) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Registro no encontrado: " + id);
        }
        repository.deleteById(id);
    }

    private void validar(RegistroEmocional r) {
        if (r.getNivelAnimo() < 1 || r.getNivelAnimo() > 5) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "nivelAnimo debe estar entre 1 y 5");
        }
        if (r.getCategoria() == null || r.getCategoria().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "categoria es obligatoria");
        }
        if (r.getEtiquetaAnimo() == null || r.getEtiquetaAnimo().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "etiquetaAnimo es obligatoria");
        }
        if (r.getNota() != null && r.getNota().length() > 500) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "nota supera los 500 caracteres");
        }
    }
}
