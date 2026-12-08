package com.adacode.controller;

import com.adacode.model.Conexao;
import com.adacode.model.Mensagem;
import com.adacode.model.Usuaria;
import com.adacode.repository.ConexaoRepository;
import com.adacode.repository.MensagemRepository;
import com.adacode.repository.UsuariaRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

@RestController
@RequestMapping("/api/mensagens")
public class MensagemController {
    private final MensagemRepository mensagemRepository;
    private final ConexaoRepository conexaoRepository;
    private final UsuariaRepository usuariaRepository;

    public MensagemController(MensagemRepository mensagemRepository,
                              ConexaoRepository conexaoRepository,
                              UsuariaRepository usuariaRepository) {
        this.mensagemRepository = mensagemRepository;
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

    private boolean saoConectados(Usuaria a, Usuaria b) {
        var direta = conexaoRepository.findBySolicitanteAndDestinatario(a, b);
        var reversa = conexaoRepository.findBySolicitanteAndDestinatario(b, a);
        return direta.filter(c -> "ACEITA".equals(c.getStatus())).isPresent()
            || reversa.filter(c -> "ACEITA".equals(c.getStatus())).isPresent();
    }

    @GetMapping("/{destinatarioId}")
    public ResponseEntity<?> listar(@PathVariable Long destinatarioId,
                                    HttpServletRequest request) {
        var atual = usuarioAtual(request);
        var destinatario = usuariaRepository.findById(destinatarioId);
        if (atual.isEmpty()) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        if (destinatario.isEmpty()) return ResponseEntity.notFound().build();
        if (!saoConectados(atual.get(), destinatario.get())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        List<Map<String, Object>> mensagens = new ArrayList<>();
        for (Mensagem m : mensagemRepository.findConversa(atual.get().getId(), destinatario.get().getId())) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", m.getId());
            item.put("texto", m.getTexto());
            item.put("remetenteId", m.getRemetente().getId());
            item.put("hora", m.getEnviadoEm() == null ? "" :
                m.getEnviadoEm().atZone(ZoneId.systemDefault())
                    .format(DateTimeFormatter.ofPattern("HH:mm")));
            mensagens.add(item);
        }
        return ResponseEntity.ok(mensagens);
    }

    @PostMapping("/{destinatarioId}")
    public ResponseEntity<?> enviar(@PathVariable Long destinatarioId,
                                    @RequestBody Map<String, String> dados,
                                    HttpServletRequest request) {
        var atual = usuarioAtual(request);
        var destinatario = usuariaRepository.findById(destinatarioId);
        if (atual.isEmpty()) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        if (destinatario.isEmpty()) return ResponseEntity.notFound().build();
        if (!saoConectados(atual.get(), destinatario.get())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        String texto = dados.get("texto");
        if (texto == null || texto.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("erro", "Digite uma mensagem."));
        }
        Mensagem mensagem = new Mensagem();
        mensagem.setRemetente(atual.get());
        mensagem.setDestinatario(destinatario.get());
        mensagem.setTexto(texto.trim());
        mensagemRepository.save(mensagem);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("status", "ENVIADA"));
    }
}
