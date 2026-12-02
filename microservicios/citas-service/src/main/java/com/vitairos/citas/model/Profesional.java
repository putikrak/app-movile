package com.vitairos.citas.model;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "profesionales")
public class Profesional {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;
    private String especialidad;
    private String modalidad;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "profesional_horarios", joinColumns = @JoinColumn(name = "profesional_id"))
    @Column(name = "horario")
    private List<String> horariosDisponibles = new ArrayList<>();

    public Profesional() {}

    public Profesional(String nombre, String especialidad, String modalidad, List<String> horarios) {
        this.nombre = nombre;
        this.especialidad = especialidad;
        this.modalidad = modalidad;
        this.horariosDisponibles = new ArrayList<>(horarios);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getEspecialidad() { return especialidad; }
    public void setEspecialidad(String especialidad) { this.especialidad = especialidad; }
    public String getModalidad() { return modalidad; }
    public void setModalidad(String modalidad) { this.modalidad = modalidad; }
    public List<String> getHorariosDisponibles() { return horariosDisponibles; }
    public void setHorariosDisponibles(List<String> h) { this.horariosDisponibles = h; }
}
