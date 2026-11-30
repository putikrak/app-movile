package com.vitairos.citas.repository;

import com.vitairos.citas.model.Cita;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CitaRepository extends JpaRepository<Cita, Long> {
    List<Cita> findAllByOrderByIdDesc();
    boolean existsByProfesionalIdAndHorarioAndEstado(Long profesionalId, String horario, String estado);
}
