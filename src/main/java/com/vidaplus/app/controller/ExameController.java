package com.vidaplus.app.controller;

import com.vidaplus.app.model.Exame;
import com.vidaplus.app.model.Profissional;
import com.vidaplus.app.model.Usuario;
import com.vidaplus.app.repository.ConsultaRepository;
import com.vidaplus.app.repository.ExameRepository;
import com.vidaplus.app.repository.ProfissionalRepository;
import com.vidaplus.app.repository.UnidadeRepository;
import com.vidaplus.app.repository.UsuarioRepository;

import org.springframework.security.core.Authentication;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/exames")
public class ExameController {

	private final ExameRepository repository;
	private final ProfissionalRepository profissionalRepository;
	private final UsuarioRepository usuarioRepository;
	private final UnidadeRepository unidadeRepository; // ← adicionado

	public ExameController(
	        ExameRepository repository,
	        ConsultaRepository consultaRepository,
	        ProfissionalRepository profissionalRepository,
	        UsuarioRepository usuarioRepository,
	        UnidadeRepository unidadeRepository  // ← adicionado
	) {
	    this.repository = repository;
	    this.profissionalRepository = profissionalRepository;
	    this.usuarioRepository = usuarioRepository;
	    this.unidadeRepository = unidadeRepository; // ← adicionado
	}
	
	
	@PreAuthorize("hasRole('ADM_GERAL')")
	@GetMapping
	public List<Exame> findAll() {
	    return repository.findAll();
	}
	
	@PreAuthorize("hasRole('ADM_GERAL')")
    @GetMapping("/{id}")
    public ResponseEntity<Exame> findById(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

	@PreAuthorize("hasRole('PROFISSIONAL')")
	@PostMapping
	public ResponseEntity<?> emitirExame(@RequestBody Exame exame, Authentication authentication) {
	    String emailUsuario = authentication.getName();

	    Usuario usuario = usuarioRepository.findByEmail(emailUsuario)
	            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado"));

	    Profissional profissional = profissionalRepository.findByUsuario(usuario)
	            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profissional não encontrado"));

	    // Verifica se a unidade existe
	    if (exame.getUnidade() == null || exame.getUnidade().getId() == null
	            || !unidadeRepository.existsById(exame.getUnidade().getId())) {
	        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
	                .body("Unidade informada não existe.");
	    }

	    // Preenche o profissional solicitante
	    exame.setProfissionalSolicitante(profissional);

	    Exame exameCriado = repository.save(exame);
	    return ResponseEntity.status(HttpStatus.CREATED).body(exameCriado);
	}


}
