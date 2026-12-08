package com.adacode.controller;

import com.adacode.model.Configuracao;
import com.adacode.repository.ConfiguracaoRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/configuracoes")
public class ConfiguracaoController {
    private final ConfiguracaoRepository repository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public ConfiguracaoController(ConfiguracaoRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/site")
    public Map<String, Object> buscarTextos() {
        return repository.findById("textos_site")
            .map(config -> converter(config.getValor()))
            .orElseGet(LinkedHashMap::new);
    }

    @PutMapping("/site")
    public ResponseEntity<Map<String, Object>> salvarTextos(@RequestBody Map<String, Object> textos,
                                                             HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || !"ADMIN".equals(session.getAttribute("USUARIO_PAPEL"))) {
            return ResponseEntity.status(403).build();
        }
        try {
            String valor = objectMapper.writeValueAsString(textos);
            Configuracao configuracao = repository.findById("textos_site")
                .orElseGet(() -> {
                    Configuracao nova = new Configuracao();
                    nova.setChave("textos_site");
                    return nova;
                });
            configuracao.setValor(valor);
            repository.save(configuracao);
            return ResponseEntity.ok(textos);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    private Map<String, Object> converter(String valor) {
        try {
            return objectMapper.readValue(valor, Map.class);
        } catch (Exception e) {
            return new LinkedHashMap<>();
        }
    }
}
