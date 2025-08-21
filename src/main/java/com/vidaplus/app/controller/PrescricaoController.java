package com.vidaplus.app.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.vidaplus.app.model.Prescricao;
import com.vidaplus.app.model.Profissional;
import com.vidaplus.app.repository.ConsultaRepository;
import com.vidaplus.app.repository.PrescricaoRepository;
import com.vidaplus.app.repository.ProfissionalRepository;


@RestController
@RequestMapping("/prescricoes")
public class PrescricaoController {

	private final PrescricaoRepository prescricaoRepository;
    private final ProfissionalRepository profissionalRepository;

    public PrescricaoController(PrescricaoRepository prescricaoRepository,
                                ConsultaRepository consultaRepository,
                                ProfissionalRepository profissionalRepository) {
        this.prescricaoRepository = prescricaoRepository;
        this.profissionalRepository = profissionalRepository;
    }
    
    @PreAuthorize("hasRole('ADM_HOSPITALAR') or hasRole('ADM_GERAL') or hasRole('PROFISSIONAL')")
    @GetMapping
    public List<Prescricao> findAll() {
        return prescricaoRepository.findAll();
    }

    @PreAuthorize("hasRole('ADM_HOSPITALAR') or hasRole('ADM_GERAL') or hasRole('PROFISSIONAL')")
    @GetMapping("/{id}")
    public ResponseEntity<Prescricao> findById(@PathVariable Long id) {
        return prescricaoRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PreAuthorize("hasRole('PROFISSIONAL')")
    @PostMapping
    public ResponseEntity<?> create(@RequestBody Prescricao prescricao, Authentication auth) {
        String email = auth.getName();

        Profissional profissional = profissionalRepository.findByUsuarioEmail(email)
            .orElseThrow(() -> new RuntimeException("Profissional não encontrado"));

        if (profissional.getCargo() != Profissional.Cargo.Médico) {
            return ResponseEntity.status(403).body("Apenas médicos podem criar prescrições.");
        }

        prescricao.setProfissional(profissional);
        prescricao.setDataPrescricao(LocalDateTime.now());

        Prescricao salva = prescricaoRepository.save(prescricao);
        return ResponseEntity.status(201).body(salva);
    }
    
    @PreAuthorize("hasRole('PROFISSIONAL')")
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Prescricao prescricao, Authentication auth) {
        String email = auth.getName();

        Profissional profissional = profissionalRepository.findByUsuarioEmail(email)
            .orElseThrow(() -> new RuntimeException("Profissional não encontrado"));

        if (profissional.getCargo() != Profissional.Cargo.Médico) {
            return ResponseEntity.status(403).body("Apenas médicos podem atualizar prescrições.");
        }

        return prescricaoRepository.findById(id).map(record -> {
            record.setDescricao(prescricao.getDescricao());
            Prescricao updated = prescricaoRepository.save(record);
            return ResponseEntity.ok(updated);
        }).orElse(ResponseEntity.notFound().build());
    }

}
