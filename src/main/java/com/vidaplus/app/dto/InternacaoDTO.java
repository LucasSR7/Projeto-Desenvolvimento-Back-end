package com.vidaplus.app.dto;

public class InternacaoDTO {

    private Long pacienteId;
    private Long unidadeId;
    private Long leitoId;  // Opcional

    private String dataEntrada;  // ISO date-time string (ex: "2025-07-12T15:30:00")
    private String dataAlta;     // Opcional

    private String motivo;
    private String observacoesEntrada;
    private String observacoesSaida;

    public InternacaoDTO() {
    }

    public Long getPacienteId() {
        return pacienteId;
    }

    public void setPacienteId(Long pacienteId) {
        this.pacienteId = pacienteId;
    }

    public Long getUnidadeId() {
        return unidadeId;
    }

    public void setUnidadeId(Long unidadeId) {
        this.unidadeId = unidadeId;
    }

    public Long getLeitoId() {
        return leitoId;
    }

    public void setLeitoId(Long leitoId) {
        this.leitoId = leitoId;
    }

    public String getDataEntrada() {
        return dataEntrada;
    }

    public void setDataEntrada(String dataEntrada) {
        this.dataEntrada = dataEntrada;
    }

    public String getDataAlta() {
        return dataAlta;
    }

    public void setDataAlta(String dataAlta) {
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
}
