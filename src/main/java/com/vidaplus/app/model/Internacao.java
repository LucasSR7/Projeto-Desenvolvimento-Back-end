package com.vidaplus.app.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "internacao")
public class Internacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "paciente_id", nullable = false)
    private Paciente paciente;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "unidade_id", nullable = false)
    private Unidade unidade;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "leito_id")
    private Leito leito;

    @Column(name = "data_entrada", nullable = false)
    private LocalDateTime dataEntrada;

    @Column(name = "data_alta")
    private LocalDateTime dataAlta;

    @Column(columnDefinition = "TEXT")
    private String motivo;

    @Column(name = "observacoes_entrada", columnDefinition = "TEXT")
    private String observacoesEntrada;

    @Column(name = "observacoes_saida", columnDefinition = "TEXT")
    private String observacoesSaida;

    public Internacao() {
    }

    // Getters e Setters

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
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

    public Leito getLeito() {
        return leito;
    }

    public void setLeito(Leito leito) {
        this.leito = leito;
    }

    public LocalDateTime getDataEntrada() {
        return dataEntrada;
    }

    public void setDataEntrada(LocalDateTime dataEntrada) {
        this.dataEntrada = dataEntrada;
    }

    public LocalDateTime getDataAlta() {
        return dataAlta;
    }

    public void setDataAlta(LocalDateTime dataAlta) {
        this.dataAlta = dataAlta;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public String getObservacoesEntrada() {
        return observacoesEntrada;
    }

    public void setObservacoesEntrada(String observacoesEntrada) {
        this.observacoesEntrada = observacoesEntrada;
    }

    public String getObservacoesSaida() {
        return observacoesSaida;
    }

    public void setObservacoesSaida(String observacoesSaida) {
        this.observacoesSaida = observacoesSaida;
    }

    @Override
    public String toString() {
        return "Internacao{" +
                "id=" + id +
                ", paciente=" + (paciente != null ? paciente.getId() : null) +
                ", unidade=" + (unidade != null ? unidade.getId() : null) +
                ", leito=" + (leito != null ? leito.getId() : null) +
                ", dataEntrada=" + dataEntrada +
                ", dataAlta=" + dataAlta +
                ", motivo='" + motivo + '\'' +
                ", observacoesEntrada='" + observacoesEntrada + '\'' +
                ", observacoesSaida='" + observacoesSaida + '\'' +
                '}';
    }
}
