package com.vidaplus.app.model;

import java.util.Objects;

import jakarta.persistence.*;

@Entity
public class Profissional {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(name = "registro_profissional", length = 30)
    private String registroProfissional;

    @Column(length = 100)
    private String especialidade;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Cargo cargo;

    @Column(length = 100)
    private String contato;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.Ativo;

    @OneToOne
    @JoinColumn(name = "usuario_id", referencedColumnName = "id")
    private Usuario usuario;

    // Getters e Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getRegistroProfissional() {
        return registroProfissional;
    }

    public void setRegistroProfissional(String registroProfissional) {
        this.registroProfissional = registroProfissional;
    }

    public String getEspecialidade() {
        return especialidade;
    }

    public void setEspecialidade(String especialidade) {
        this.especialidade = especialidade;
    }

    public Cargo getCargo() {
        return cargo;
    }

    public void setCargo(Cargo cargo) {
        this.cargo = cargo;
    }

    public String getContato() {
        return contato;
    }

    public void setContato(String contato) {
        this.contato = contato;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    @Override
    public String toString() {
        return "Profissional{" +
                "id=" + id +
                ", nome='" + nome + '\'' +
                ", registroProfissional='" + registroProfissional + '\'' +
                ", especialidade='" + especialidade + '\'' +
                ", cargo=" + cargo +
                ", contato='" + contato + '\'' +
                ", status=" + status +
                ", usuario=" + (usuario != null ? usuario.getId() : null) +
                '}';
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, nome, registroProfissional, especialidade, cargo, contato, status, usuario);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Profissional other = (Profissional) obj;
        return Objects.equals(id, other.id);
    }

    // Enum Cargo
    public enum Cargo {
        Médico, Enfermeiro, Técnico
    }

    // Enum Status
    public enum Status {
        Ativo, Inativo
    }
}
