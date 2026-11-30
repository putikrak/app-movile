package com.vitairos.registros.service;

import com.vitairos.registros.model.RegistroEmocional;
import com.vitairos.registros.repository.RegistroRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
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
class RegistroServiceTest {

    @Mock RegistroRepository repository;
    @InjectMocks RegistroService service;

    private RegistroEmocional valido() {
        RegistroEmocional r = new RegistroEmocional();
        r.setNivelAnimo(4);
        r.setEtiquetaAnimo("Bien");
        r.setCategoria("Estudios/Académico");
        r.setNota("Avancé con la entrega");
        return r;
    }

    @Test
    void crear_asignaFechaYGuarda() {
        when(repository.save(any(RegistroEmocional.class))).thenAnswer(i -> i.getArgument(0));

        RegistroEmocional creado = service.crear(valido());

        assertNotNull(creado.getFechaHora());
        assertNull(creado.getId());
        verify(repository).save(creado);
    }

    @Test
    void crear_rechazaNivelFueraDeRango() {
        RegistroEmocional r = valido();
        r.setNivelAnimo(9);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.crear(r));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verify(repository, never()).save(any());
    }

    @Test
    void crear_rechazaCategoriaVacia() {
        RegistroEmocional r = valido();
        r.setCategoria(" ");
        assertThrows(ResponseStatusException.class, () -> service.crear(r));
    }

    @Test
    void obtener_noExiste_lanza404() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.obtener(99L));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void listar_devuelveLoDelRepositorio() {
        when(repository.findAllByOrderByIdDesc()).thenReturn(List.of(valido()));
        assertEquals(1, service.listar().size());
    }

    @Test
    void actualizar_modificaLosCampos() {
        RegistroEmocional existente = valido();
        existente.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.save(any(RegistroEmocional.class))).thenAnswer(i -> i.getArgument(0));

        RegistroEmocional cambios = valido();
        cambios.setNota("Nota editada");
        RegistroEmocional resultado = service.actualizar(1L, cambios);

        assertEquals("Nota editada", resultado.getNota());
        assertEquals(1L, resultado.getId());
    }

    @Test
    void eliminar_existente_borra() {
        when(repository.existsById(1L)).thenReturn(true);
        service.eliminar(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void eliminar_inexistente_lanza404() {
        when(repository.existsById(5L)).thenReturn(false);
        assertThrows(ResponseStatusException.class, () -> service.eliminar(5L));
        verify(repository, never()).deleteById(any());
    }
}
