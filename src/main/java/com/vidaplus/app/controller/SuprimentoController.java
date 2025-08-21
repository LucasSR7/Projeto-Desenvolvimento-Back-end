package com.vidaplus.app.controller;

import com.vidaplus.app.model.Suprimento;
import com.vidaplus.app.model.Usuario;
import com.vidaplus.app.repository.SuprimentoRepository;
import com.vidaplus.app.repository.UnidadeRepository;
import com.vidaplus.app.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/suprimentos")
public class SuprimentoController {

    @Autowired
    private SuprimentoRepository suprimentoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private UnidadeRepository unidadeRepository;

    @PreAuthorize("hasRole('ADM_SUPRIMENTOS')")
    @GetMapping
    public ResponseEntity<List<Suprimento>> getAll() {
        return ResponseEntity.ok(suprimentoRepository.findAll());
    }

    @PreAuthorize("hasRole('ADM_SUPRIMENTOS')")
    @GetMapping("/{id}")
    public ResponseEntity<Suprimento> getById(@PathVariable Long id) {
        return suprimentoRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PreAuthorize("hasRole('ADM_SUPRIMENTOS')")
    @PostMapping
    public ResponseEntity<?> create(@RequestBody Suprimento suprimento, Principal principal) {
        String email = principal.getName();

        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuário logado não encontrado."));

        if (suprimento.getUnidade() == null || suprimento.getUnidade().getId() == null) {
            return ResponseEntity.badRequest().body("Unidade é obrigatória.");
        }

        if (!unidadeRepository.existsById(suprimento.getUnidade().getId())) {
            return ResponseEntity.badRequest().body("Unidade não encontrada.");
        }

        suprimento.setUsuario(usuario);

        Suprimento saved = suprimentoRepository.save(suprimento);
        return ResponseEntity.created(URI.create("/suprimentos/" + saved.getId())).body(saved);
    }

    @PreAuthorize("hasRole('ADM_SUPRIMENTOS')")
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Suprimento atualizacao, Principal principal) {
        return suprimentoRepository.findById(id).map(suprimento -> {

            suprimento.setNome(atualizacao.getNome());
            suprimento.setDescricao(atualizacao.getDescricao());
            suprimento.setQuantidadeEstoque(atualizacao.getQuantidadeEstoque());
            suprimento.setUnidadeMedida(atualizacao.getUnidadeMedida());

            if (atualizacao.getUnidade() != null && atualizacao.getUnidade().getId() != null) {
                if (!unidadeRepository.existsById(atualizacao.getUnidade().getId())) {
                    return ResponseEntity.badRequest().body("Unidade informada não existe.");
                }
                suprimento.setUnidade(atualizacao.getUnidade());
            }

            Suprimento updated = suprimentoRepository.save(suprimento);
            return ResponseEntity.ok(updated);

        }).orElse(ResponseEntity.notFound().build());
    }
    @PreAuthorize("hasRole('ADM_SUPRIMENTOS')")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        return suprimentoRepository.findById(id).map(suprimento -> {
            suprimentoRepository.delete(suprimento);
            return ResponseEntity.noContent().build(); // Retorna 204 No Content
        }).orElse(ResponseEntity.notFound().build());
    }

}
