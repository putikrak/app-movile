package com.vitairos.registros.model;

import jakarta.persistence.*;

/** Registro emocional SINTÉTICO (sin datos reales de salud). */
@Entity
@Table(name = "registros")
public class RegistroEmocional {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int nivelAnimo;          // 1 a 5
    private String etiquetaAnimo;    // "Bien", "Neutro"...
    private String categoria;        // "Estudios/Académico", "Sueño/Descanso"...

    @Column(length = 500)
    private String nota;

    private String fechaHora;        // dd/MM/yyyy HH:mm

    public RegistroEmocional() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public int getNivelAnimo() { return nivelAnimo; }
    public void setNivelAnimo(int nivelAnimo) { this.nivelAnimo = nivelAnimo; }
    public String getEtiquetaAnimo() { return etiquetaAnimo; }
    public void setEtiquetaAnimo(String etiquetaAnimo) { this.etiquetaAnimo = etiquetaAnimo; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public String getNota() { return nota; }
    public void setNota(String nota) { this.nota = nota; }
    public String getFechaHora() { return fechaHora; }
    public void setFechaHora(String fechaHora) { this.fechaHora = fechaHora; }
}
