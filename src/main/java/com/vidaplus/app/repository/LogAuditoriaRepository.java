package com.vidaplus.app.repository;

import com.vidaplus.app.model.LogAuditoria;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LogAuditoriaRepository extends JpaRepository<LogAuditoria, Long> {
	List<LogAuditoria> findByUsuarioId(Long usuarioId);
}
