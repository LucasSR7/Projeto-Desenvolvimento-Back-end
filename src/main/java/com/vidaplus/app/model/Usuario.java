package com.vidaplus.app.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "usuario")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(name = "senha_hash", nullable = false, length = 255)
    private String senhaHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoUsuario tipo;

    private Boolean ativo;

    @Column(name = "criado_em", nullable = false, updatable = false,
            columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP")
    private LocalDateTime criadoEm;

    @ManyToOne
    @JoinColumn(name = "unidade_id", referencedColumnName = "id")
    private Unidade unidade;

    public Usuario() {
    }

    public enum TipoUsuario {
        PACIENTE,
        PROFISSIONAL,
        ADM_GERAL,
        ADM_HOSPITALAR,
        ADM_FINANCEIRO,
        ADM_SUPRIMENTOS,
        ADM_TI
    }

    @PrePersist
    protected void onCreate() {
        this.criadoEm = LocalDateTime.now();
        if (this.ativo == null) {
            this.ativo = true;
        }
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getSenhaHash() { return senhaHash; }
    public void setSenhaHash(String senhaHash) { this.senhaHash = senhaHash; }

    public TipoUsuario getTipo() { return tipo; }
    public void setTipo(TipoUsuario tipo) { this.tipo = tipo; }

    public Boolean getAtivo() { return ativo; }
    public void setAtivo(Boolean ativo) { this.ativo = ativo; }

    public LocalDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }

    public Unidade getUnidade() { return unidade; }
    public void setUnidade(Unidade unidade) { this.unidade = unidade; }

    @Override
    public String toString() {
        return "Usuario{" +
               "id=" + id +
               ", email='" + email + '\'' +
               ", tipo=" + tipo +
               ", ativo=" + ativo +
               ", criadoEm=" + criadoEm +
               ", unidade=" + (unidade != null ? unidade.getId() : null) +
               '}';
    }
}
