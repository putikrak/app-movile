package com.vitairos.citas;

import com.vitairos.citas.model.Profesional;
import com.vitairos.citas.repository.ProfesionalRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.List;

@SpringBootApplication
public class CitasServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CitasServiceApplication.class, args);
    }

    /** Carga profesionales FICTICIOS la primera vez que arranca el servicio. */
    @Bean
    CommandLineRunner cargarProfesionales(ProfesionalRepository repo) {
        return args -> {
            if (repo.count() == 0) {
                repo.save(new Profesional("Dra. Natalia Silva", "Psicología Clínica y Ansiedad Académica",
                        "Teleatención / Online", List.of("Mañana 10:00 hrs", "Tarde 15:30 hrs", "Tarde 17:00 hrs")));
                repo.save(new Profesional("Ps. Carlos Mendoza", "Orientación Vocacional y Gestión del Estrés",
                        "Presencial / Teleatención", List.of("Mañana 11:30 hrs", "Tarde 16:00 hrs")));
                repo.save(new Profesional("Mg. Valentina Reyes", "Tutora de Bienestar y Hábitos de Estudio",
                        "Teleatención / Online", List.of("Tarde 14:00 hrs", "Tarde 18:00 hrs")));
            }
        };
    }
}
