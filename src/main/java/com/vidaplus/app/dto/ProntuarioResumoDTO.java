package com.vidaplus.app.dto;

import java.time.LocalDate;

public class ProntuarioResumoDTO {

    private Long id;
    private LocalDate data;
    private String diagnostico;
    private String historicoClinico;

    public ProntuarioResumoDTO(Long id, LocalDate data, String diagnostico, String historicoClinico) {
        this.id = id;
        this.data = data;
        this.diagnostico = diagnostico;
        this.historicoClinico = historicoClinico;
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LocalDate getData() { return data; }
    public void setData(LocalDate data) { this.data = data; }

    public String getDiagnostico() { return diagnostico; }
    public void setDiagnostico(String diagnostico) { this.diagnostico = diagnostico; }

    public String getHistoricoClinico() { return historicoClinico; }
    public void setHistoricoClinico(String historicoClinico) { this.historicoClinico = historicoClinico; }
}
