package com.vidaplus.app.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.vidaplus.app.model.Profissional;
import com.vidaplus.app.repository.ProfissionalRepository;

@RestController
@RequestMapping("/profissionais")
public class ProfissionalController {

    private final ProfissionalRepository repository;

    public ProfissionalController(ProfissionalRepository repository) {
        this.repository = repository;
    }
    
    @PreAuthorize("hasRole('ADM_HOSPITALAR') or hasRole('ADM_GERAL')")
    @GetMapping
    public List<Profissional> findAll() {
        return repository.findAll();
    }
    
    @PreAuthorize("hasRole('ADM_GERAL')")
    @GetMapping("/unidade/{unidadeId}")
    public ResponseEntity<List<Profissional>> findProfissionaisPorUnidade(@PathVariable Long unidadeId) {
        List<Profissional> profissionais = repository.findByUnidadeId(unidadeId);

        if (profissionais.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(profissionais);
    }

    
    @PreAuthorize("hasRole('ADM_HOSPITALAR') or hasRole('ADM_GERAL')")
    @GetMapping("/{id}")
    public ResponseEntity<Profissional> findById(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PreAuthorize("hasRole('ADM_GERAL')")
    @PostMapping
    public Profissional create(@RequestBody Profissional profissional) {
        return repository.save(profissional);
    }
    
    @PreAuthorize("hasRole('ADM_GERAL')")
    @PutMapping("/{id}")
    public ResponseEntity<Profissional> update(@PathVariable Long id, @RequestBody Profissional profissional) {
        return repository.findById(id).map(record -> {
            record.setNome(profissional.getNome());
            record.setRegistroProfissional(profissional.getRegistroProfissional());
            record.setEspecialidade(profissional.getEspecialidade());
            record.setCargo(profissional.getCargo());
            record.setContato(profissional.getContato());
            record.setStatus(profissional.getStatus());
            record.setUsuario(profissional.getUsuario());
            Profissional updated = repository.save(record);
            return ResponseEntity.ok().body(updated);
        }).orElse(ResponseEntity.notFound().build());
    }
}
