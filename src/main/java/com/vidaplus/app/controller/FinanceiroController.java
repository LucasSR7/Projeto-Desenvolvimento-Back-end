package com.vidaplus.app.controller;

import com.vidaplus.app.model.Financeiro;
import com.vidaplus.app.model.Usuario;
import com.vidaplus.app.repository.FinanceiroRepository;
import com.vidaplus.app.repository.UnidadeRepository;
import com.vidaplus.app.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/financeiros")
public class FinanceiroController {

    @Autowired
    private FinanceiroRepository financeiroRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private UnidadeRepository unidadeRepository;

    // GET /financeiros
    @PreAuthorize("hasRole('ADM_FINANCEIRO')")
    @GetMapping
    public ResponseEntity<List<Financeiro>> getAll() {
        List<Financeiro> lista = financeiroRepository.findAll();
        return ResponseEntity.ok(lista);
    }

    // GET /financeiros/{id}
    @PreAuthorize("hasRole('ADM_FINANCEIRO')")
    @GetMapping("/{id}")
    public ResponseEntity<Financeiro> getById(@PathVariable Long id) {
        return financeiroRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // POST /financeiros
    @PreAuthorize("hasRole('ADM_FINANCEIRO')")
    @PostMapping
    public ResponseEntity<?> create(@RequestBody Financeiro financeiro, Authentication authentication) {
        String email = authentication.getName();

        // Busca o usuário logado pelo e-mail
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuário logado não encontrado"));

        if (financeiro.getUnidade() == null || financeiro.getUnidade().getId() == null) {
            return ResponseEntity.badRequest().body("Unidade é obrigatória.");
        }

        if (!unidadeRepository.existsById(financeiro.getUnidade().getId())) {
            return ResponseEntity.badRequest().body("Unidade não encontrada.");
        }

        // Seta o usuário logado no financeiro
        financeiro.setUsuario(usuario);

        Financeiro saved = financeiroRepository.save(financeiro);
        return ResponseEntity.created(URI.create("/financeiros/" + saved.getId())).body(saved);
    }
    
    @PreAuthorize("hasRole('ADM_FINANCEIRO')")
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Financeiro financeiroAtualizado, Authentication authentication) {
        String email = authentication.getName();

        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuário logado não encontrado"));

        return financeiroRepository.findById(id).map(financeiro -> {

            // Atualiza apenas os campos permitidos
            financeiro.setTitulo(financeiroAtualizado.getTitulo());
            financeiro.setDescricao(financeiroAtualizado.getDescricao());
            financeiro.setDataGeracao(financeiroAtualizado.getDataGeracao());
            financeiro.setPeriodoInicio(financeiroAtualizado.getPeriodoInicio());
            financeiro.setPeriodoFim(financeiroAtualizado.getPeriodoFim());
            financeiro.setTotalReceita(financeiroAtualizado.getTotalReceita());
            financeiro.setTotalDespesa(financeiroAtualizado.getTotalDespesa());

            // Valida e atualiza a unidade (se enviada)
            if (financeiroAtualizado.getUnidade() != null && financeiroAtualizado.getUnidade().getId() != null) {
                if (!unidadeRepository.existsById(financeiroAtualizado.getUnidade().getId())) {
                    return ResponseEntity.badRequest().body("Unidade não encontrada.");
                }
                financeiro.setUnidade(financeiroAtualizado.getUnidade());
            }

            // Atualiza o usuário responsável pela edição
            financeiro.setUsuario(usuario);

            Financeiro updated = financeiroRepository.save(financeiro);
            return ResponseEntity.ok(updated);

        }).orElse(ResponseEntity.notFound().build());
    }


}
