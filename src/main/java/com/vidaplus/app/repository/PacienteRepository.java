package com.vidaplus.app.repository;

import com.vidaplus.app.model.Paciente;
import com.vidaplus.app.model.Usuario;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PacienteRepository extends JpaRepository<Paciente, Long> {
    Optional<Paciente> findByCpf(String cpf);
    Optional<Paciente> findByUsuario(Usuario usuario);
    List<Paciente> findByUsuario_Unidade_Id(Long unidadeId);
    boolean existsByCpf(String cpf);
    
    @Query("SELECT p FROM Paciente p WHERE p.usuario.unidade.id = :unidadeId AND p.usuario.tipo = 'PACIENTE'")
    List<Paciente> findPacientesByUnidadeId(@Param("unidadeId") Long unidadeId);
    
}
