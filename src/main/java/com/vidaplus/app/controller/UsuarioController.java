package com.vidaplus.app.controller;

import com.vidaplus.app.model.Usuario;
import com.vidaplus.app.repository.UnidadeRepository;
import com.vidaplus.app.repository.UsuarioRepository;
import com.vidaplus.app.service.LogAuditoriaService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final UnidadeRepository unidadeRepository;
    private final LogAuditoriaService logService;

    public UsuarioController(
            UsuarioRepository repository,
            PasswordEncoder passwordEncoder,
            UnidadeRepository unidadeRepository,
            LogAuditoriaService logService
    ) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.unidadeRepository = unidadeRepository;
        this.logService = logService;
    }

    @PreAuthorize("hasRole('ADM_GERAL')")
    @GetMapping
    public List<Usuario> findAll() {
        return repository.findAll();
    }

    @PreAuthorize("hasRole('ADM_GERAL')")
    @GetMapping("/{id}")
    public ResponseEntity<?> findById(@PathVariable Long id) {
        return repository.findById(id)
                .map(usuario -> ResponseEntity.ok().body(usuario))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Usuario usuario, HttpServletRequest request) {
        System.out.println("Recebendo novo usuário: " + usuario.getEmail());

        if (usuario.getEmail() == null || usuario.getEmail().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("erro", "Email é obrigatório"));
        }

        if (repository.findByEmail(usuario.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("erro", "Email já cadastrado"));
        }

        if (usuario.getSenhaHash() == null || usuario.getSenhaHash().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("erro", "Senha é obrigatória"));
        }

        if (usuario.getUnidade() != null) {
            if (usuario.getUnidade().getId() == null) {
                return ResponseEntity.badRequest().body(Map.of("erro", "ID da unidade é obrigatório"));
            }

            var unidadeOptional = unidadeRepository.findById(usuario.getUnidade().getId());
            if (unidadeOptional.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("erro", "Unidade informada não existe"));
            }

            usuario.setUnidade(unidadeOptional.get());
        }

        usuario.setSenhaHash(passwordEncoder.encode(usuario.getSenhaHash()));
        usuario.setAtivo(true);

        Usuario novoUsuario = repository.save(usuario);

        logService.registrar("CRIACAO_USUARIO", novoUsuario.getId(), getClientIp(request));

        return ResponseEntity.status(201).body(novoUsuario);
    }

    @PreAuthorize("hasRole('ADM_GERAL')")
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Usuario usuario, HttpServletRequest request) {
        return repository.findById(id).map(record -> {
            record.setEmail(usuario.getEmail());

            if (usuario.getSenhaHash() != null && !usuario.getSenhaHash().isBlank()) {
                record.setSenhaHash(passwordEncoder.encode(usuario.getSenhaHash()));
            }

            record.setTipo(usuario.getTipo());
            record.setAtivo(usuario.getAtivo());

            if (usuario.getUnidade() != null) {
                record.setUnidade(usuario.getUnidade());
            }

            Usuario updated = repository.save(record);

            logService.registrar("EDICAO_USUARIO", updated.getId(), getClientIp(request));

            return ResponseEntity.ok().body(updated);
        }).orElse(ResponseEntity.notFound().build());
    }

    // Método auxiliar

    private String getClientIp(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        return xfHeader == null ? request.getRemoteAddr() : xfHeader.split(",")[0];
    }
}
