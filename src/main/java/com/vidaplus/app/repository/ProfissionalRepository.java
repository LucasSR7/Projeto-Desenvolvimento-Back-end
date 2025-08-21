package com.vidaplus.app.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.vidaplus.app.model.Profissional;
import com.vidaplus.app.model.Usuario;

@Repository
public interface ProfissionalRepository extends JpaRepository<Profissional, Long> {
	Optional<Profissional> findByUsuario(Usuario usuario);
	Optional<Profissional> findByUsuarioId(Long usuarioId);
	@Query("SELECT p FROM Profissional p WHERE p.usuario.unidade.id = :unidadeId")
	List<Profissional> findByUnidadeId(@Param("unidadeId") Long unidadeId);
	Optional<Profissional> findByUsuarioEmail(String email);

}
