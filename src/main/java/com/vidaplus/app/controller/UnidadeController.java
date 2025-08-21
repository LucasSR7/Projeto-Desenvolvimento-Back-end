package com.vidaplus.app.controller;

import com.vidaplus.app.model.Unidade;
import com.vidaplus.app.model.Usuario;
import com.vidaplus.app.repository.UnidadeRepository;
import com.vidaplus.app.repository.UsuarioRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/unidades")
public class UnidadeController {

    private final UnidadeRepository repository;
    private final UsuarioRepository usuarioRepository;

    public UnidadeController(UnidadeRepository repository, UsuarioRepository usuarioRepository) {
        this.repository = repository;
        this.usuarioRepository = usuarioRepository;
    }
    
    @PreAuthorize("hasRole('ADM_GERAL')")
    @GetMapping
    public List<Unidade> findAll() {
        return repository.findAll();
    }
    
    @PreAuthorize("hasRole('ADM_GERAL')")
    @GetMapping("/{id}")
    public ResponseEntity<?> findById(@PathVariable Long id) {
        return repository.findById(id)
                .map(unidade -> ResponseEntity.ok().body(unidade))
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PreAuthorize("hasRole('ADM_GERAL')")
    @PostMapping
    public ResponseEntity<?> create(@RequestBody Unidade unidade, Authentication authentication) {
        if (unidade.getNome() == null || unidade.getNome().isBlank()) {
            return ResponseEntity.badRequest().body("Nome é obrigatório");
        }
        if (unidade.getTipo() == null) {
            return ResponseEntity.badRequest().body("Tipo é obrigatório");
        }

        // Obtém o email do usuário logado
        String email = authentication.getName();

        Usuario usuario = usuarioRepository.findByEmail(email).orElse(null);
        if (usuario == null) {
            return ResponseEntity.status(401).body("Usuário não encontrado");
        }

        // Permitir só usuário do tipo ADM_GERAL
        if (!"ADM_GERAL".equals(usuario.getTipo().name())) {
            return ResponseEntity.status(403).body("Acesso negado: apenas ADM_GERAL pode cadastrar unidade");
        }

        Unidade novaUnidade = repository.save(unidade);
        return ResponseEntity.status(201).body(novaUnidade);
    }
    
    @PreAuthorize("hasRole('ADM_GERAL')")
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Unidade unidade) {
        return repository.findById(id).map(record -> {
            record.setNome(unidade.getNome());
            record.setEndereco(unidade.getEndereco());
            record.setTipo(unidade.getTipo());
            record.setTelefone(unidade.getTelefone());
            Unidade updated = repository.save(record);
            return ResponseEntity.ok().body(updated);
        }).orElse(ResponseEntity.notFound().build());
    }
    
}
