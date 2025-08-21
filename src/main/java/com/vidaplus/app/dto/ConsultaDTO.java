package com.vidaplus.app.dto;

import java.time.LocalDateTime;

public class ConsultaDTO {

    private Long id;
    private LocalDateTime dataHora;
    private String tipo;
    private String status;
    private String notas;
    private String linkAcesso;
    private String plataforma;

    // Dados do paciente (resumo)
    private Long pacienteId;
    private String pacienteNome;

    // Dados do profissional (resumo)
    private Long profissionalId;
    private String profissionalNome;

    // Construtor
    public ConsultaDTO(
            Long id,
            LocalDateTime dataHora,
            String tipo,
            String status,
            String notas,
            String linkAcesso,
            String plataforma,
            Long pacienteId,
            String pacienteNome,
            Long profissionalId,
            String profissionalNome
    ) {
        this.id = id;
        this.dataHora = dataHora;
        this.tipo = tipo;
        this.status = status;
        this.notas = notas;
        this.linkAcesso = linkAcesso;
        this.plataforma = plataforma;
        this.pacienteId = pacienteId;
        this.pacienteNome = pacienteNome;
        this.profissionalId = profissionalId;
        this.profissionalNome = profissionalNome;
    }

    // Getters e Setters

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LocalDateTime getDataHora() { return dataHora; }
    public void setDataHora(LocalDateTime dataHora) { this.dataHora = dataHora; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getNotas() { return notas; }
    public void setNotas(String notas) { this.notas = notas; }

    public String getLinkAcesso() { return linkAcesso; }
    public void setLinkAcesso(String linkAcesso) { this.linkAcesso = linkAcesso; }

    public String getPlataforma() { return plataforma; }
    public void setPlataforma(String plataforma) { this.plataforma = plataforma; }

    public Long getPacienteId() { return pacienteId; }
    public void setPacienteId(Long pacienteId) { this.pacienteId = pacienteId; }

    public String getPacienteNome() { return pacienteNome; }
    public void setPacienteNome(String pacienteNome) { this.pacienteNome = pacienteNome; }

    public Long getProfissionalId() { return profissionalId; }
    public void setProfissionalId(Long profissionalId) { this.profissionalId = profissionalId; }

    public String getProfissionalNome() { return profissionalNome; }
    public void setProfissionalNome(String profissionalNome) { this.profissionalNome = profissionalNome; }
}
