package com.vidaplus.app.repository;

import com.vidaplus.app.model.Consulta;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ConsultaRepository extends JpaRepository<Consulta, Long> {
    List<Consulta> findByPacienteId(Long pacienteId);
    Optional<Consulta> findByProfissionalIdAndDataHora(Long profissionalId, LocalDateTime dataHora);
    List<Consulta> findByProfissionalId(Long profissionalId);
    boolean existsByProfissionalIdAndPacienteIdAndStatus(Long profissionalId, Long pacienteId, Consulta.StatusConsulta status);
    boolean existsByProfissionalIdAndPacienteId(Long profissionalId, Long pacienteId);
    
    @Query("SELECT c FROM Consulta c WHERE c.profissional.id = :profissionalId AND c.paciente.id = :pacienteId ORDER BY c.dataHora DESC")
    Optional<Consulta> findTopByProfissionalIdAndPacienteIdOrderByDataHoraDesc(@Param("profissionalId") Long profissionalId, @Param("pacienteId") Long pacienteId);

}
