package com.vidaplus.app.model;

import java.util.Objects;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Column;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;

import java.time.LocalDate;

@Entity
public class Prontuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate data;

    @Column(columnDefinition = "TEXT")
    private String diagnostico;

    @Column(name = "historico_clinico", columnDefinition = "TEXT")
    private String historicoClinico;

    @ManyToOne
    @JoinColumn(name = "paciente_id", nullable = false)
    private Paciente paciente;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public String getDiagnostico() {
        return diagnostico;
    }

    public void setDiagnostico(String diagnostico) {
        this.diagnostico = diagnostico;
    }

    public String getHistoricoClinico() {
        return historicoClinico;
    }

    public void setHistoricoClinico(String historicoClinico) {
        this.historicoClinico = historicoClinico;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public void setPaciente(Paciente paciente) {
        this.paciente = paciente;
    }

    @Override
    public String toString() {
        return "Prontuario [id=" + id + ", data=" + data + ", diagnostico=" + diagnostico + ", historicoClinico="
                + historicoClinico + ", paciente=" + (paciente != null ? paciente.getId() : "null") + "]";
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, data, diagnostico, historicoClinico, paciente);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        Prontuario other = (Prontuario) obj;
        return Objects.equals(id, other.id) && Objects.equals(data, other.data)
                && Objects.equals(diagnostico, other.diagnostico) && Objects.equals(historicoClinico, other.historicoClinico)
                && Objects.equals(paciente, other.paciente);
    }
}
