package com.vidaplus.app.model;

import java.time.LocalDateTime;
import java.util.Objects;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;

@Entity
public class Prescricao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime dataPrescricao;

    private String descricao;

    @ManyToOne
    @JoinColumn(name = "consulta_id")
    private Consulta consulta;

    @ManyToOne
    @JoinColumn(name = "profissional_id")
    private Profissional profissional;

    @ManyToOne
    @JoinColumn(name = "paciente_id")
    private Paciente paciente;

    // Getters e setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getDataPrescricao() {
        return dataPrescricao;
    }

    public void setDataPrescricao(LocalDateTime dataPrescricao) {
        this.dataPrescricao = dataPrescricao;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public Consulta getConsulta() {
        return consulta;
    }

    public void setConsulta(Consulta consulta) {
        this.consulta = consulta;
    }

    public Profissional getProfissional() {
        return profissional;
    }

    public void setProfissional(Profissional profissional) {
        this.profissional = profissional;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public void setPaciente(Paciente paciente) {
        this.paciente = paciente;
    }

    // hashCode, equals e toString

    @Override
    public int hashCode() {
        return Objects.hash(id, dataPrescricao, descricao, consulta, profissional, paciente);
    }

    @Override
    public boolean equals(Object obj) {
        if(this == obj) return true;
        if(obj == null || getClass() != obj.getClass()) return false;
        Prescricao other = (Prescricao) obj;
        return Objects.equals(id, other.id)
            && Objects.equals(dataPrescricao, other.dataPrescricao)
            && Objects.equals(descricao, other.descricao)
            && Objects.equals(consulta, other.consulta)
            && Objects.equals(profissional, other.profissional)
            && Objects.equals(paciente, other.paciente);
    }

    @Override
    public String toString() {
        return "Prescricao [id=" + id + ", dataPrescricao=" + dataPrescricao + ", descricao=" + descricao
                + ", consulta=" + consulta + ", profissional=" + profissional + ", paciente=" + paciente + "]";
    }
}
