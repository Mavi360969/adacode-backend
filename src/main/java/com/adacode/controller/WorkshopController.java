package com.adacode.controller;

import com.adacode.model.Workshop;
import com.adacode.repository.WorkshopRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/workshops")
public class WorkshopController {

    @Autowired
    private WorkshopRepository repository;

    @GetMapping
    public List<Workshop> listarTodos() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Workshop> buscarPorId(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Workshop> criar(@RequestBody Workshop workshop,
                                          HttpServletRequest request) {
        if (!eAdmin(request)) return ResponseEntity.status(403).build();
        return ResponseEntity.ok(repository.save(workshop));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Workshop> atualizar(@PathVariable Long id, @RequestBody Workshop dados,
                                              HttpServletRequest request) {
        if (!eAdmin(request)) return ResponseEntity.status(403).build();
        return repository.findById(id).map(w -> {
            w.setTitulo(dados.getTitulo());
            w.setPalestrante(dados.getPalestrante());
            w.setCargoPalestrante(dados.getCargoPalestrante());
            w.setDataInicio(dados.getDataInicio());
            w.setDuracaoMinutos(dados.getDuracaoMinutos());
            w.setFormato(dados.getFormato());
            w.setLocalizacao(dados.getLocalizacao());
            w.setVagasTotais(dados.getVagasTotais());
            w.setDescricao(dados.getDescricao());
            return ResponseEntity.ok(repository.save(w));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id,
                                        HttpServletRequest request) {
        if (!eAdmin(request)) return ResponseEntity.status(403).build();
        if (!repository.existsById(id)) return ResponseEntity.notFound().build();
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private boolean eAdmin(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session != null && "ADMIN".equals(session.getAttribute("USUARIO_PAPEL"));
    }
}