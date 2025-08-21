package com.vidaplus.app.controller;

import com.vidaplus.app.dto.ConsultaDTO;
import com.vidaplus.app.model.Consulta;
import com.vidaplus.app.model.Paciente;
import com.vidaplus.app.model.Profissional;
import com.vidaplus.app.model.Usuario;
import com.vidaplus.app.repository.ConsultaRepository;
import com.vidaplus.app.repository.PacienteRepository;
import com.vidaplus.app.repository.ProfissionalRepository;
import com.vidaplus.app.repository.UsuarioRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/consultas")
public class ConsultaController {

    private final ConsultaRepository repository;
    private final UsuarioRepository usuarioRepository;
    private final PacienteRepository pacienteRepository;
    private final ProfissionalRepository profissionalRepository;

    public ConsultaController(
            ConsultaRepository consultaRepository,
            UsuarioRepository usuarioRepository,
            ProfissionalRepository profissionalRepository,
            PacienteRepository pacienteRepository
    ) {
        this.repository = consultaRepository;
        this.usuarioRepository = usuarioRepository;
        this.profissionalRepository = profissionalRepository;
        this.pacienteRepository = pacienteRepository;
    }

    @PreAuthorize("hasRole('ADM_HOSPITALAR') or hasRole('ADM_GERAL')")
    @GetMapping
    public List<Consulta> findAll() {
        return repository.findAll();
    }
    
    @PreAuthorize("hasRole('PACIENTE')")
    @GetMapping("/paciente/minhas")
    public ResponseEntity<?> listarMinhasConsultas(Authentication authentication) {
        try {
            String emailUsuario = authentication.getName();
            Usuario usuario = usuarioRepository.findByEmail(emailUsuario)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado"));

            Paciente paciente = pacienteRepository.findByUsuario(usuario)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Paciente não encontrado"));

            List<Consulta> consultas = repository.findByPacienteId(paciente.getId());

            List<ConsultaDTO> dtos = consultas.stream().map(c -> new ConsultaDTO(
                    null,
                    c.getDataHora(),
                    c.getTipo().name(),
                    c.getStatus().name(),
                    c.getNotas(),
                    c.getLinkAcesso(),
                    c.getPlataforma(),
                    null,       // já carregado
                    paciente.getNome(),         // já carregado
                    null,
                    c.getProfissional().getNome()
                ))
            		.toList();

            return ResponseEntity.ok(dtos);

        } catch (Exception e) {
            e.printStackTrace(); // imprime stack trace no console
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                 .body("Erro interno: " + e.getClass().getName() + " — " + e.getMessage());
        }
    }

    @PreAuthorize("hasRole('ADM_HOSPITALAR') or hasRole('ADM_GERAL')")
    @GetMapping("/{id}")
    public ResponseEntity<Consulta> findById(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PreAuthorize("hasRole('ADM_HOSPITALAR')")
    @PostMapping("/agendamento")
    public ResponseEntity<?> create(@RequestBody Consulta consulta) {
        if (consulta.getProfissional() == null || consulta.getProfissional().getId() == null) {
            return ResponseEntity.badRequest().body("Profissional é obrigatório.");
        }

        if (consulta.getDataHora() == null) {
            return ResponseEntity.badRequest().body("Data e hora da consulta são obrigatórias.");
        }

        boolean existeConflito = repository
                .findByProfissionalIdAndDataHora(consulta.getProfissional().getId(), consulta.getDataHora())
                .isPresent();

        if (existeConflito) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body("Já existe uma consulta agendada com este profissional para o horário informado.");
        }

        Consulta createdConsulta = repository.save(consulta);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdConsulta);
    }
    
    @PreAuthorize("hasRole('PACIENTE')")
    @PostMapping("/agendamento/paciente")
    public ResponseEntity<?> criarConsultaComoPaciente(@RequestBody Consulta consulta, Authentication authentication) {
        String emailUsuario = authentication.getName();

        Usuario usuario = usuarioRepository.findByEmail(emailUsuario)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado"));

        if (usuario.getTipo() != Usuario.TipoUsuario.PACIENTE) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Apenas pacientes podem agendar consultas por aqui.");
        }

        Paciente paciente = pacienteRepository.findByUsuario(usuario)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Paciente não encontrado"));

        if (consulta.getProfissional() == null || consulta.getProfissional().getId() == null) {
            return ResponseEntity.badRequest().body("Profissional é obrigatório.");
        }

        if (consulta.getDataHora() == null) {
            return ResponseEntity.badRequest().body("Data e hora da consulta são obrigatórias.");
        }

        boolean existeConflito = repository
                .findByProfissionalIdAndDataHora(consulta.getProfissional().getId(), consulta.getDataHora())
                .isPresent();

        if (existeConflito) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body("Já existe uma consulta agendada com este profissional para o horário informado.");
        }

        // Define o paciente autenticado como dono da consulta
        consulta.setPaciente(paciente);

        Consulta createdConsulta = repository.save(consulta);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdConsulta);
    }

    
    @PreAuthorize("hasRole('PROFISSIONAL')")
    @GetMapping("/profissional/minhas")
    public ResponseEntity<?> listarMinhasConsultasProfissional(Authentication authentication) {

        String emailUsuario = authentication.getName();

        Usuario usuario = usuarioRepository.findByEmail(emailUsuario)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado"));

        Profissional profissional = profissionalRepository.findByUsuario(usuario)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profissional não encontrado"));

        List<Consulta> consultas = repository.findByProfissionalId(profissional.getId());

        List<ConsultaDTO> dtos = consultas.stream()
                .map(c -> new ConsultaDTO(
                        null,
                        c.getDataHora(),
                        c.getTipo().name(),
                        c.getStatus().name(),
                        c.getNotas(),
                        c.getLinkAcesso(),
                        c.getPlataforma(),
                        null,
                        c.getPaciente().getNome(),
                        null,
                        profissional.getNome()
                ))
                .toList();

        return ResponseEntity.ok(dtos);
    }


    @PreAuthorize("hasRole('ADM_HOSPITALAR')")
    @PutMapping("/{id}/telemedicina")
    public ResponseEntity<?> atualizarDadosConsultaOnline(
            @PathVariable Long id,
            @RequestBody Consulta atualizacaoParcial
    ) {
        return repository.findById(id)
                .map(consultaExistente -> {
                    if (consultaExistente.getTipo() != Consulta.TipoConsulta.ONLINE) {
                        return ResponseEntity.badRequest().body("Apenas consultas do tipo ONLINE podem receber link de acesso e plataforma.");
                    }

                    // Atualiza os campos se fornecidos
                    if (atualizacaoParcial.getLinkAcesso() != null) {
                        consultaExistente.setLinkAcesso(atualizacaoParcial.getLinkAcesso());
                    }

                    if (atualizacaoParcial.getPlataforma() != null) {
                        consultaExistente.setPlataforma(atualizacaoParcial.getPlataforma());
                    }

                    Consulta atualizada = repository.save(consultaExistente);
                    return ResponseEntity.ok(atualizada);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    
    @PreAuthorize("hasRole('ADM_HOSPITALAR') or hasRole('ADM_GERAL')")
    @PutMapping("/{id}")
    public ResponseEntity<Consulta> update(@PathVariable Long id, @RequestBody Consulta consulta) {
        return repository.findById(id)
                .map(existingConsulta -> {
                    existingConsulta.setDataHora(consulta.getDataHora());
                    existingConsulta.setTipo(consulta.getTipo());
                    existingConsulta.setStatus(consulta.getStatus());
                    existingConsulta.setNotas(consulta.getNotas());
                    existingConsulta.setPaciente(consulta.getPaciente());
                    existingConsulta.setProfissional(consulta.getProfissional());

                    Consulta updatedConsulta = repository.save(existingConsulta);
                    return ResponseEntity.ok(updatedConsulta);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PreAuthorize("hasRole('PACIENTE')")
    @PutMapping("/{id}/cancelar")
    public ResponseEntity<?> cancelarConsulta(@PathVariable Long id, Authentication authentication) {
        String emailUsuario = authentication.getName();

        Usuario usuario = usuarioRepository.findByEmail(emailUsuario)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado"));

        Paciente paciente = pacienteRepository.findByUsuario(usuario)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Paciente não encontrado"));

        Consulta consulta = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Consulta não encontrada"));

        if (!consulta.getPaciente().getId().equals(paciente.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Você só pode cancelar suas próprias consultas.");
        }

        if (consulta.getStatus() != Consulta.StatusConsulta.AGENDADA) {
            return ResponseEntity.badRequest().body("Apenas consultas com status AGENDADA podem ser canceladas.");
        }

        consulta.setStatus(Consulta.StatusConsulta.CANCELADA);
        consulta.setNotas("Cancelada pelo paciente");
        repository.save(consulta);

        return ResponseEntity.ok(consulta);
    }
}
