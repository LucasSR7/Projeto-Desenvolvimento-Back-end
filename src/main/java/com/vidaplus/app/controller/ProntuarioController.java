package com.vidaplus.app.controller;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.vidaplus.app.model.Profissional;
import com.vidaplus.app.model.Prontuario;
import com.vidaplus.app.model.Usuario;
import com.vidaplus.app.repository.ProfissionalRepository;
import com.vidaplus.app.repository.ProntuarioRepository;
import com.vidaplus.app.repository.UsuarioRepository;
import com.vidaplus.app.dto.ProntuarioResumoDTO;

@RestController
@RequestMapping("/prontuarios")
public class ProntuarioController {

    private final ProntuarioRepository repository;
    private final UsuarioRepository usuarioRepository;
    private final ProfissionalRepository profissionalRepository;

    public ProntuarioController(ProntuarioRepository repository, UsuarioRepository usuarioRepository, ProfissionalRepository profissionalRepository) {
        this.repository = repository;
        this.usuarioRepository = usuarioRepository;
        this.profissionalRepository = profissionalRepository;  // corrigido aqui
    }

    
    @PreAuthorize("hasRole('PROFISSIONAL') or hasRole('ADM_GERAL')")
    @GetMapping
    public List<Prontuario> findAll() {
        return repository.findAll();
    }

    @PreAuthorize("hasRole('PROFISSIONAL') or hasRole('ADM_GERAL')")
    @GetMapping("/{id}")
    public ResponseEntity<Prontuario> findById(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PreAuthorize("hasRole('PROFISSIONAL')")
    @GetMapping("/historico/{idPaciente}")
    public ResponseEntity<?> findByPacienteId(@PathVariable Long idPaciente) {

        List<Prontuario> prontuarios = repository.findByPacienteId(idPaciente);

        if (prontuarios.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Nenhum prontuário encontrado para o paciente ID " + idPaciente);
        }

        List<ProntuarioResumoDTO> result = prontuarios.stream()
                .map(p -> new ProntuarioResumoDTO(
                        p.getId(),
                        p.getData(),
                        p.getDiagnostico(),
                        p.getHistoricoClinico()
                ))
                .toList();

        return ResponseEntity.ok(result);
    }

    
    @PreAuthorize("hasRole('PROFISSIONAL')")
    @PostMapping
    public ResponseEntity<?> create(@RequestBody Prontuario prontuario, Authentication authentication) {
        String emailUsuario = authentication.getName();

        Usuario usuario = usuarioRepository.findByEmail(emailUsuario)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado"));

        Profissional profissional = profissionalRepository.findByUsuario(usuario)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profissional não encontrado"));

        if (profissional.getCargo() != Profissional.Cargo.Enfermeiro) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body("Apenas profissionais do tipo ENFERMEIRO podem criar prontuários.");
        }

        Prontuario salvo = repository.save(prontuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(salvo);
    }
    
    @PreAuthorize("hasRole('PROFISSIONAL')")
    @PutMapping("/{id}")
    public ResponseEntity<Prontuario> update(@PathVariable Long id, @RequestBody Prontuario prontuario) {
        return repository.findById(id).map(record -> {
            record.setData(prontuario.getData());
            record.setDiagnostico(prontuario.getDiagnostico());
            record.setHistoricoClinico(prontuario.getHistoricoClinico());
            record.setPaciente(prontuario.getPaciente());
            Prontuario updated = repository.save(record);
            return ResponseEntity.ok().body(updated);
        }).orElse(ResponseEntity.notFound().build());
    }

}
