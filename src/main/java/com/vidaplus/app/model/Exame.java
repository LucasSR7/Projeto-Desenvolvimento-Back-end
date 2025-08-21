package com.vidaplus.app.model;

import jakarta.persistence.*;
import java.util.Objects;

@Entity
public class Exame {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String tipo;
    
    private String resultado;

    @Column(name = "data_agendada")
    private String dataAgendada;

    @ManyToOne
    @JoinColumn(name = "paciente_id", nullable = false)
    private Paciente paciente;

    @ManyToOne
    @JoinColumn(name = "unidade_id", nullable = false)
    private Unidade unidade;

    @ManyToOne
    @JoinColumn(name = "profissional_solicitante_id", nullable = false)
    private Profissional profissionalSolicitante;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getResultado() {
        return resultado;
    }

    public void setResultado(String resultado) {
        this.resultado = resultado;
    }

    public String getDataAgendada() {
        return dataAgendada;
    }

    public void setDataAgendada(String dataAgendada) {
        this.dataAgendada = dataAgendada;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public void setPaciente(Paciente paciente) {
        this.paciente = paciente;
    }

    public Unidade getUnidade() {
        return unidade;
    }

    public void setUnidade(Unidade unidade) {
        this.unidade = unidade;
    }

    public Profissional getProfissionalSolicitante() {
        return profissionalSolicitante;
    }

    public void setProfissionalSolicitante(Profissional profissionalSolicitante) {
        this.profissionalSolicitante = profissionalSolicitante;
    }

    @Override
    public String toString() {
        return "Exame{" +
                "id=" + id +
                ", tipo='" + tipo + '\'' +
                ", dataAgendada='" + dataAgendada + '\'' +
                ", resultado='" + resultado + '\'' +
                ", paciente=" + paciente +
                ", unidade=" + unidade +
                ", profissionalSolicitante=" + profissionalSolicitante +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Exame exame = (Exame) o;
        return Objects.equals(id, exame.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
