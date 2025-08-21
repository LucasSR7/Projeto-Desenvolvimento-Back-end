package com.vidaplus.app.controller;

import com.vidaplus.app.model.LogAuditoria;
import com.vidaplus.app.repository.LogAuditoriaRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/logs")
public class LogAuditoriaController {

    private final LogAuditoriaRepository repository;

    public LogAuditoriaController(LogAuditoriaRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<LogAuditoria> listarTodos() {
        return repository.findAll();
    }

    @GetMapping("/usuario/{usuarioId}")
    public List<LogAuditoria> listarPorUsuario(@PathVariable Long usuarioId) {
        return repository.findByUsuarioId(usuarioId);
    }
}
