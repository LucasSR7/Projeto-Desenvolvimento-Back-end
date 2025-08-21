package com.vidaplus.app.controller;

import com.vidaplus.app.model.Leito;       // <- ESSENCIAL
import com.vidaplus.app.model.Unidade;
import com.vidaplus.app.model.Usuario;
import com.vidaplus.app.repository.LeitoRepository;
import com.vidaplus.app.repository.UnidadeRepository;
import com.vidaplus.app.repository.UsuarioRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/leitos")
public class LeitoController {

    private final LeitoRepository repository;
    private final UnidadeRepository unidadeRepository;
    private final UsuarioRepository usuarioRepository;

    public LeitoController(LeitoRepository repository,
                           UnidadeRepository unidadeRepository,
                           UsuarioRepository usuarioRepository) {
        this.repository = repository;
        this.unidadeRepository = unidadeRepository;
        this.usuarioRepository = usuarioRepository;
    }
    
    @PreAuthorize("hasRole('ADM_GERAL')")
    @GetMapping
    public List<Leito> findAll() {
        return repository.findAll();
    }
    
    @PreAuthorize("hasRole('ADM_GERAL')")
    @GetMapping("/{id}")
    public ResponseEntity<?> findById(@PathVariable Long id) {
        return repository.findById(id)
                .map(leito -> ResponseEntity.ok().body(leito))
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PreAuthorize("hasRole('ADM_GERAL')")
    @PostMapping
    public ResponseEntity<?> create(@RequestBody Leito leito, Authentication authentication) {
        if (leito.getNumero() == null || leito.getNumero().isBlank()) {
            return ResponseEntity.badRequest().body("Número do leito é obrigatório");
        }
        if (leito.getTipo() == null) {
            return ResponseEntity.badRequest().body("Tipo de leito é obrigatório");
        }
        if (leito.getUnidade() == null || leito.getUnidade().getId() == null) {
            return ResponseEntity.badRequest().body("Unidade é obrigatória");
        }

        Unidade unidade = unidadeRepository.findById(leito.getUnidade().getId()).orElse(null);
        if (unidade == null) {
            return ResponseEntity.badRequest().body("Unidade não encontrada");
        }

        String email = authentication.getName();
        Usuario usuario = usuarioRepository.findByEmail(email).orElse(null);
        if (usuario == null) {
            return ResponseEntity.status(401).body("Usuário não autenticado");
        }

        if (!"ADM_GERAL".equals(usuario.getTipo().name())) {
            return ResponseEntity.status(403).body("Apenas ADM_GERAL pode cadastrar leitos");
        }

        leito.setUnidade(unidade);
        Leito salvo = repository.save(leito);
        return ResponseEntity.status(201).body(salvo);
    }
    
    @PreAuthorize("hasRole('ADM_GERAL')")
    @PutMapping("/{id}")
    public ResponseEntity<?> updateLeito(@PathVariable Long id, @RequestBody Leito leitoAtualizado) {
        return repository.findById(id).map(leito -> {
            // Atualiza campos se vierem no request
            if (leitoAtualizado.getNumero() != null) leito.setNumero(leitoAtualizado.getNumero());
            if (leitoAtualizado.getStatus() != null) leito.setStatus(leitoAtualizado.getStatus());
            if (leitoAtualizado.getTipo() != null) leito.setTipo(leitoAtualizado.getTipo());

            // Atualiza unidade se fornecida e existe
            if (leitoAtualizado.getUnidade() != null && leitoAtualizado.getUnidade().getId() != null) {
                var unidade = unidadeRepository.findById(leitoAtualizado.getUnidade().getId());
                if (unidade.isEmpty()) {
                    return ResponseEntity.badRequest().body("Unidade informada não existe");
                }
                leito.setUnidade(unidade.get());
            }

            Leito salvo = repository.save(leito);
            return ResponseEntity.ok(salvo);
        }).orElse(ResponseEntity.status(404).body("Leito não encontrado"));
    }

}
