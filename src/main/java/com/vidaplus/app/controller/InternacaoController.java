package com.vidaplus.app.controller;

import com.vidaplus.app.dto.InternacaoDTO;
import com.vidaplus.app.model.Internacao;
import com.vidaplus.app.model.Leito;
import com.vidaplus.app.repository.InternacaoRepository;
import com.vidaplus.app.repository.PacienteRepository;
import com.vidaplus.app.repository.UnidadeRepository;
import com.vidaplus.app.repository.LeitoRepository;

import java.time.OffsetDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/internacoes")
public class InternacaoController {

	private final PacienteRepository pacienteRepository;
	private final UnidadeRepository unidadeRepository;
	private final LeitoRepository leitoRepository;
	private final InternacaoRepository internacaoRepository;

    public InternacaoController(PacienteRepository pacienteRepository,
            UnidadeRepository unidadeRepository,
            LeitoRepository leitoRepository,
            InternacaoRepository internacaoRepository) {
	this.pacienteRepository = pacienteRepository;
	this.unidadeRepository = unidadeRepository;
	this.leitoRepository = leitoRepository;
	this.internacaoRepository = internacaoRepository;
	}

    @PreAuthorize("hasRole('ADM_HOSPITALAR') or hasRole('ADM_GERAL')")
    @GetMapping
    public List<Internacao> findAll() {
        return internacaoRepository.findAll();
    }
    
    @PreAuthorize("hasRole('ADM_HOSPITALAR') or hasRole('ADM_GERAL')")
    @GetMapping("/{id}")
    public ResponseEntity<?> findById(@PathVariable Integer id) {
        return internacaoRepository.findById(id)
                .map(internacao -> ResponseEntity.ok().body(internacao))
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PreAuthorize("hasRole('ADM_HOSPITALAR')")
    @PostMapping
    public ResponseEntity<?> create(@RequestBody InternacaoDTO dto) {
        if (dto.getPacienteId() == null) {
            return ResponseEntity.badRequest().body("Paciente é obrigatório");
        }
        if (dto.getUnidadeId() == null) {
            return ResponseEntity.badRequest().body("Unidade é obrigatória");
        }
        if (dto.getDataEntrada() == null || dto.getDataEntrada().isBlank()) {
            return ResponseEntity.badRequest().body("Data de entrada é obrigatória");
        }

        var pacienteOpt = pacienteRepository.findById(dto.getPacienteId());
        if (pacienteOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("Paciente não encontrado");
        }

        var unidadeOpt = unidadeRepository.findById(dto.getUnidadeId());
        if (unidadeOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("Unidade não encontrada");
        }

        Leito leito = null;
        if (dto.getLeitoId() != null) {
            var leitoOpt = leitoRepository.findById(dto.getLeitoId());
            if (leitoOpt.isEmpty()) {
                return ResponseEntity.badRequest().body("Leito não encontrado");
            }
            leito = leitoOpt.get();
        }

        Internacao internacao = new Internacao();
        internacao.setPaciente(pacienteOpt.get());
        internacao.setUnidade(unidadeOpt.get());
        internacao.setLeito(leito);

        try {
            internacao.setDataEntrada(OffsetDateTime.parse(dto.getDataEntrada()).toLocalDateTime());

            if (dto.getDataAlta() != null && !dto.getDataAlta().isBlank()) {
                internacao.setDataAlta(OffsetDateTime.parse(dto.getDataAlta()).toLocalDateTime());
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Data inválida. Use formato ISO 8601");
        }

        internacao.setMotivo(dto.getMotivo());
        internacao.setObservacoesEntrada(dto.getObservacoesEntrada());
        internacao.setObservacoesSaida(dto.getObservacoesSaida());

        // Salva
        Internacao salvo = internacaoRepository.save(internacao);

        // Converte a entidade salva de volta para DTO para resposta
        InternacaoDTO responseDTO = new InternacaoDTO();
        responseDTO.setDataEntrada(salvo.getDataEntrada().toString());
        responseDTO.setDataAlta(salvo.getDataAlta() != null ? salvo.getDataAlta().toString() : null);
        responseDTO.setMotivo(salvo.getMotivo());
        responseDTO.setObservacoesEntrada(salvo.getObservacoesEntrada());
        responseDTO.setObservacoesSaida(salvo.getObservacoesSaida());

        return ResponseEntity.status(201).body(responseDTO);
    }

    @PreAuthorize("hasRole('ADM_HOSPITALAR')")
    @PutMapping("/{id}/alta")
    public ResponseEntity<?> darAlta(@PathVariable Integer id, @RequestBody InternacaoDTO dto) {
        Optional<Internacao> opt = internacaoRepository.findById(id);

        if (opt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Internacao internacao = opt.get();

        // Verifica se já existe alta
        if (internacao.getDataAlta() != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Este paciente já recebeu alta anteriormente.");
        }

        if (dto.getDataAlta() == null || dto.getDataAlta().isBlank()) {
            return ResponseEntity.badRequest().body("Data de alta é obrigatória");
        }

        try {
            OffsetDateTime offsetAlta = OffsetDateTime.parse(dto.getDataAlta());
            internacao.setDataAlta(offsetAlta.toLocalDateTime());
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body("Data de alta inválida. Use formato ISO 8601 (ex: yyyy-MM-ddTHH:mm:ss±hh:mm)");
        }

        internacao.setObservacoesSaida(dto.getObservacoesSaida());

        Internacao salvo = internacaoRepository.save(internacao);

        // Monta o DTO de retorno
        InternacaoDTO retorno = new InternacaoDTO();
        retorno.setPacienteId(salvo.getPaciente().getId());
        retorno.setUnidadeId(salvo.getUnidade().getId());
        retorno.setLeitoId(salvo.getLeito() != null ? salvo.getLeito().getId() : null);
        retorno.setDataEntrada(salvo.getDataEntrada().toString());
        retorno.setDataAlta(salvo.getDataAlta() != null ? salvo.getDataAlta().toString() : null);
        retorno.setMotivo(salvo.getMotivo());
        retorno.setObservacoesEntrada(salvo.getObservacoesEntrada());
        retorno.setObservacoesSaida(salvo.getObservacoesSaida());

        return ResponseEntity.ok(retorno);
    }
    
    
    @PreAuthorize("hasRole('ADM_HOSPITALAR')")
    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(@PathVariable Integer id, @RequestBody InternacaoDTO dto) {
        return internacaoRepository.findById(id).map(internacao -> {
            
            // Atualiza paciente se informado
            if (dto.getPacienteId() != null) {
                var pacienteOpt = pacienteRepository.findById(dto.getPacienteId());
                if (pacienteOpt.isEmpty()) {
                    return ResponseEntity.badRequest().body("Paciente não encontrado");
                }
                internacao.setPaciente(pacienteOpt.get());
            }

            // Atualiza unidade se informado
            if (dto.getUnidadeId() != null) {
                var unidadeOpt = unidadeRepository.findById(dto.getUnidadeId());
                if (unidadeOpt.isEmpty()) {
                    return ResponseEntity.badRequest().body("Unidade não encontrada");
                }
                internacao.setUnidade(unidadeOpt.get());
            }

            // Atualiza leito se informado
            if (dto.getLeitoId() != null) {
                var leitoOpt = leitoRepository.findById(dto.getLeitoId());
                if (leitoOpt.isEmpty()) {
                    return ResponseEntity.badRequest().body("Leito não encontrado");
                }
                internacao.setLeito(leitoOpt.get());
            }

            // Datas
            try {
                if (dto.getDataEntrada() != null && !dto.getDataEntrada().isBlank()) {
                    OffsetDateTime offsetEntrada = OffsetDateTime.parse(dto.getDataEntrada());
                    internacao.setDataEntrada(offsetEntrada.toLocalDateTime());
                }
                if (dto.getDataAlta() != null && !dto.getDataAlta().isBlank()) {
                    OffsetDateTime offsetAlta = OffsetDateTime.parse(dto.getDataAlta());
                    internacao.setDataAlta(offsetAlta.toLocalDateTime());
                }
            } catch (Exception e) {
                return ResponseEntity.badRequest().body("Data inválida. Use formato ISO 8601 (ex: yyyy-MM-ddTHH:mm:ss±hh:mm)");
            }

            // Demais campos
            if (dto.getMotivo() != null) {
                internacao.setMotivo(dto.getMotivo());
            }
            if (dto.getObservacoesEntrada() != null) {
                internacao.setObservacoesEntrada(dto.getObservacoesEntrada());
            }
            if (dto.getObservacoesSaida() != null) {
                internacao.setObservacoesSaida(dto.getObservacoesSaida());
            }

            Internacao atualizado = internacaoRepository.save(internacao);
            return ResponseEntity.ok(atualizado);

        }).orElse(ResponseEntity.notFound().build());
    }


}
