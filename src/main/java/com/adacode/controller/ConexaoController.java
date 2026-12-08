package com.adacode.controller;

import com.adacode.model.Conexao;
import com.adacode.model.Usuaria;
import com.adacode.repository.ConexaoRepository;
import com.adacode.repository.UsuariaRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/conexoes")
public class ConexaoController {
    private final ConexaoRepository conexaoRepository;
    private final UsuariaRepository usuariaRepository;

    public ConexaoController(ConexaoRepository conexaoRepository,
                             UsuariaRepository usuariaRepository) {
        this.conexaoRepository = conexaoRepository;
        this.usuariaRepository = usuariaRepository;
    }

    private Optional<Usuaria> usuarioAtual(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || !(session.getAttribute("USUARIO_ID") instanceof Long id)) {
            return Optional.empty();
        }
        return usuariaRepository.findById(id);
    }

    @GetMapping("/estado")
    public ResponseEntity<?> estado(HttpServletRequest request) {
        var atual = usuarioAtual(request);
        if (atual.isEmpty()) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        List<Map<String, Object>> conexoes = new ArrayList<>();
        List<Map<String, Object>> enviadas = new ArrayList<>();
        List<Map<String, Object>> recebidas = new ArrayList<>();

        for (Conexao c : conexaoRepository.findTodasDoUsuario(atual.get().getId())) {
            Usuaria outro = c.getSolicitante().getId().equals(atual.get().getId())
                ? c.getDestinatario()
                : c.getSolicitante();
            Map<String, Object> perfil = perfilPublico(outro);
            if ("ACEITA".equals(c.getStatus())) {
                conexoes.add(perfil);
            } else if ("PENDENTE".equals(c.getStatus()) &&
                       c.getSolicitante().getId().equals(atual.get().getId())) {
                enviadas.add(perfil);
            } else if ("PENDENTE".equals(c.getStatus()) &&
                       c.getDestinatario().getId().equals(atual.get().getId())) {
                recebidas.add(perfil);
            }
        }

        Map<String, Object> resultado = new LinkedHashMap<>();
        resultado.put("conexoes", conexoes);
        resultado.put("solicitacoesEnviadas", enviadas);
        resultado.put("solicitacoesRecebidas", recebidas);
        return ResponseEntity.ok(resultado);
    }

    @PostMapping("/{destinatarioId}/solicitacao")
    public ResponseEntity<?> solicitar(@PathVariable Long destinatarioId,
                                       HttpServletRequest request) {
        var atual = usuarioAtual(request);
        if (atual.isEmpty()) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        var destino = usuariaRepository.findById(destinatarioId);
        if (destino.isEmpty()) return ResponseEntity.notFound().build();
        if (atual.get().getId().equals(destino.get().getId())) {
            return ResponseEntity.badRequest().body(Map.of("erro", "Você não pode se conectar consigo mesma."));
        }

        var reversa = conexaoRepository.findBySolicitanteAndDestinatario(destino.get(), atual.get());
        if (reversa.isPresent() && "PENDENTE".equals(reversa.get().getStatus())) {
            reversa.get().setStatus("ACEITA");
            conexaoRepository.save(reversa.get());
            return ResponseEntity.ok(Map.of("status", "ACEITA"));
        }

        var existente = conexaoRepository.findBySolicitanteAndDestinatario(atual.get(), destino.get());
        if (existente.isPresent()) {
            if ("ACEITA".equals(existente.get().getStatus())) {
                return ResponseEntity.ok(Map.of("status", "ACEITA"));
            }
            return ResponseEntity.ok(Map.of("status", existente.get().getStatus()));
        }

        Conexao nova = new Conexao();
        nova.setSolicitante(atual.get());
        nova.setDestinatario(destino.get());
        nova.setStatus("PENDENTE");
        conexaoRepository.save(nova);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("status", "PENDENTE"));
    }

    @PostMapping("/{solicitanteId}/aceitar")
    public ResponseEntity<?> aceitar(@PathVariable Long solicitanteId,
                                     HttpServletRequest request) {
        var atual = usuarioAtual(request);
        if (atual.isEmpty()) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        var solicitante = usuariaRepository.findById(solicitanteId);
        if (solicitante.isEmpty()) return ResponseEntity.notFound().build();

        var solicitacao = conexaoRepository.findBySolicitanteAndDestinatario(solicitante.get(), atual.get());
        if (solicitacao.isEmpty() || !"PENDENTE".equals(solicitacao.get().getStatus())) {
            return ResponseEntity.notFound().build();
        }
        solicitacao.get().setStatus("ACEITA");
        conexaoRepository.save(solicitacao.get());
        return ResponseEntity.ok(Map.of("status", "ACEITA"));
    }

    @DeleteMapping("/{usuarioId}")
    public ResponseEntity<Void> remover(@PathVariable Long usuarioId,
                                        HttpServletRequest request) {
        var atual = usuarioAtual(request);
        var outro = usuariaRepository.findById(usuarioId);
        if (atual.isEmpty()) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        if (outro.isEmpty()) return ResponseEntity.notFound().build();

        var direta = conexaoRepository.findBySolicitanteAndDestinatario(atual.get(), outro.get());
        var reversa = conexaoRepository.findBySolicitanteAndDestinatario(outro.get(), atual.get());
        if (direta.isPresent()) conexaoRepository.delete(direta.get());
        if (reversa.isPresent()) conexaoRepository.delete(reversa.get());
        return ResponseEntity.noContent().build();
    }

    private Map<String, Object> perfilPublico(Usuaria u) {
        Map<String, Object> perfil = new LinkedHashMap<>();
        perfil.put("id", u.getId());
        perfil.put("nomeCompleto", u.getNomeCompleto());
        perfil.put("email", u.getEmail());
        perfil.put("fotoPerfil", u.getFotoPerfil());
        perfil.put("tituloProfissional", u.getTituloProfissional());
        perfil.put("momentoCarreira", u.getMomentoCarreira());
        perfil.put("area", u.getArea());
        perfil.put("cidade", u.getCidade());
        perfil.put("bio", u.getBio());
        perfil.put("formacao", u.getFormacao());
        perfil.put("habilidades", u.getHabilidades());
        return perfil;
    }
}
