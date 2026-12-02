package com.vitairos.citas.model;

import jakarta.persistence.*;

/** Cita FICTICIA entre un usuario de prueba y un profesional ficticio. */
@Entity
@Table(name = "citas")
public class Cita {

    public static final String AGENDADA = "AGENDADA";
    public static final String CANCELADA = "CANCELADA";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long profesionalId;
    private String profesionalNombre;
    private String horario;
    private String estado;
    private String creadaEn;

    public Cita() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getProfesionalId() { return profesionalId; }
    public void setProfesionalId(Long profesionalId) { this.profesionalId = profesionalId; }
    public String getProfesionalNombre() { return profesionalNombre; }
    public void setProfesionalNombre(String n) { this.profesionalNombre = n; }
    public String getHorario() { return horario; }
    public void setHorario(String horario) { this.horario = horario; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getCreadaEn() { return creadaEn; }
    public void setCreadaEn(String creadaEn) { this.creadaEn = creadaEn; }
}
