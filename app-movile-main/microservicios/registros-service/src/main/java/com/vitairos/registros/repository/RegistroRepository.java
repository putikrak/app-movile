package com.vitairos.registros.repository;

import com.vitairos.registros.model.RegistroEmocional;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RegistroRepository extends JpaRepository<RegistroEmocional, Long> {
    List<RegistroEmocional> findAllByOrderByIdDesc();
}
