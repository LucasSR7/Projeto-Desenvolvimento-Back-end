package com.vidaplus.app.controller;

import com.vidaplus.app.model.Paciente;
import com.vidaplus.app.model.Usuario;
import com.vidaplus.app.repository.PacienteRepository;
import com.vidaplus.app.repository.UsuarioRepository;
import com.vidaplus.app.dto.PacienteDTO;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/pacientes")
public class PacienteController {

    private final PacienteRepository repository;
    private final UsuarioRepository usuarioRepository;
    private final PacienteRepository pacienteRepository;

    public PacienteController(PacienteRepository repository, UsuarioRepository usuarioRepository, PacienteRepository pacienteRepository) {
        this.repository = repository;
        this.usuarioRepository = usuarioRepository;
        this.pacienteRepository = pacienteRepository;
    }
    
    @PreAuthorize("hasRole('ADM_HOSPITALAR') or hasRole('ADM_GERAL')")
    @GetMapping
    public List<Paciente> findAll() {
        return repository.findAll();
    }
    
    @PreAuthorize("hasRole('ADM_HOSPITALAR') or hasRole('ADM_GERAL')")
    @GetMapping("/{id}")
    public ResponseEntity<?> findById(@PathVariable Long id) {
        return repository.findById(id)
                .map(paciente -> ResponseEntity.ok().body(paciente))
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PreAuthorize("hasRole('ADM_HOSPITALAR')")
    @GetMapping("/unidade/{unidadeId}")
    public ResponseEntity<List<Paciente>> findPacientesByUnidade(@PathVariable Long unidadeId) {
        List<Paciente> pacientes = pacienteRepository.findPacientesByUnidadeId(unidadeId);
        if (pacientes.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(pacientes);
    }
    
    @PreAuthorize("hasRole('ADM_HOSPITALAR') or hasRole('ADM_GERAL')")
    @PostMapping
    public ResponseEntity<?> create(@RequestBody PacienteDTO dto) {
        if (dto.getNome() == null || dto.getNome().isBlank()) {
            return ResponseEntity.badRequest().body("Nome é obrigatório");
        }
        if (dto.getCpf() == null || dto.getCpf().isBlank()) {
            return ResponseEntity.badRequest().body("CPF é obrigatório");
        }

        // Remove tudo que não for número para validar o tamanho
        String cpfLimpo = dto.getCpf().replaceAll("\\D", "");
        if (cpfLimpo.length() != 11) {
            return ResponseEntity.badRequest().body("CPF inválido: deve conter exatamente 11 números.");
        }

        if (repository.existsByCpf(dto.getCpf())) {
            return ResponseEntity.badRequest().body("CPF já cadastrado");
        }
        if (dto.getUsuarioId() == null) {
            return ResponseEntity.badRequest().body("ID do usuário é obrigatório");
        }

        Usuario usuario = usuarioRepository.findById(dto.getUsuarioId()).orElse(null);
        if (usuario == null) {
            return ResponseEntity.status(404).body("Usuário não encontrado");
        }

        Paciente paciente = new Paciente();
        paciente.setNome(dto.getNome());
        paciente.setCpf(dto.getCpf());
        paciente.setTelefone(dto.getTelefone());
        paciente.setEndereco(dto.getEndereco());
        paciente.setUsuario(usuario);

        try {
            paciente.setDataNascimento(LocalDate.parse(dto.getDataNascimento()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Data de nascimento inválida. Use o formato yyyy-MM-dd.");
        }

        Paciente novoPaciente = repository.save(paciente);
        return ResponseEntity.status(201).body(novoPaciente);
    }

    @PreAuthorize("hasRole('ADM_HOSPITALAR') or hasRole('ADM_GERAL')")
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Paciente paciente) {
        return repository.findById(id).map(record -> {
            record.setNome(paciente.getNome());
            record.setCpf(paciente.getCpf());
            record.setTelefone(paciente.getTelefone());
            record.setDataNascimento(paciente.getDataNascimento());
            record.setEndereco(paciente.getEndereco());
            Paciente atualizado = repository.save(record);
            return ResponseEntity.ok().body(atualizado);
        }).orElse(ResponseEntity.notFound().build());
    }

}
