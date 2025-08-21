package com.vidaplus.app.service;

import com.vidaplus.app.model.LogAuditoria;
import com.vidaplus.app.repository.LogAuditoriaRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class LogAuditoriaService {

    private final LogAuditoriaRepository repository;

    public LogAuditoriaService(LogAuditoriaRepository repository) {
        this.repository = repository;
    }

    public void registrar(String acao, Long usuarioId, String ipOrigem) {
        LogAuditoria log = new LogAuditoria();
        log.setAcao(acao);
        log.setUsuarioId(usuarioId);
        log.setIpOrigem(ipOrigem);
        log.setDataHora(LocalDateTime.now());
        repository.save(log);
    }
}
