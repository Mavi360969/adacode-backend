package com.adacode.controller;

import com.adacode.model.Candidatura;
import com.adacode.model.Usuaria;
import com.adacode.repository.CandidaturaRepository;
import com.adacode.repository.UsuariaRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/candidaturas")
public class CandidaturaController {
    private final CandidaturaRepository candidaturaRepository;
    private final UsuariaRepository usuariaRepository;

    public CandidaturaController(CandidaturaRepository candidaturaRepository,
                                 UsuariaRepository usuariaRepository) {
        this.candidaturaRepository = candidaturaRepository;
        this.usuariaRepository = usuariaRepository;
    }

    private Optional<Usuaria> usuarioAtual(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || !(session.getAttribute("USUARIO_ID") instanceof Long id)) {
            return Optional.empty();
        }
        return usuariaRepository.findById(id);
    }

    @GetMapping("/minhas")
    public ResponseEntity<?> minhas(HttpServletRequest request) {
        var atual = usuarioAtual(request);
        if (atual.isEmpty()) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        List<Map<String, Object>> resposta = new ArrayList<>();
        for (Candidatura c : candidaturaRepository.findByUsuariaOrderByIdDesc(atual.get())) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", c.getVagaExternaId());
            item.put("titulo", c.getTitulo());
            item.put("empresa", c.getEmpresa());
            item.put("etapaAtual", c.getEtapaAtual());
            resposta.add(item);
        }
        return ResponseEntity.ok(resposta);
    }

    @PostMapping
    public ResponseEntity<?> criar(@RequestBody Map<String, Object> dados,
                                   HttpServletRequest request) {
        var atual = usuarioAtual(request);
        if (atual.isEmpty()) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        String vagaId = String.valueOf(dados.get("id"));
        if (vagaId == null || vagaId.isBlank() || "null".equals(vagaId)) {
            return ResponseEntity.badRequest().body(Map.of("erro", "Vaga inválida."));
        }

        var existente = candidaturaRepository.findByUsuariaAndVagaExternaId(atual.get(), vagaId);
        if (existente.isPresent()) return ResponseEntity.ok(Map.of("status", "JA_CANDIDATADA"));

        Candidatura candidatura = new Candidatura();
        candidatura.setUsuaria(atual.get());
        candidatura.setVagaExternaId(vagaId);
        candidatura.setTitulo(String.valueOf(dados.getOrDefault("titulo", "")));
        candidatura.setEmpresa(String.valueOf(dados.getOrDefault("empresa", "")));
        candidatura.setEtapaAtual(1);
        candidaturaRepository.save(candidatura);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("status", "CANDIDATADA"));
    }

    @DeleteMapping("/{vagaId}")
    public ResponseEntity<Void> cancelar(@PathVariable String vagaId,
                                         HttpServletRequest request) {
        var atual = usuarioAtual(request);
        if (atual.isEmpty()) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        candidaturaRepository.findByUsuariaAndVagaExternaId(atual.get(), vagaId)
            .ifPresent(candidaturaRepository::delete);
        return ResponseEntity.noContent().build();
    }
}
