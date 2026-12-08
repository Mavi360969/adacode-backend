package com.adacode.controller;

import com.adacode.model.Vaga;
import com.adacode.repository.VagaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vagas")
public class VagaController {

    @Autowired
    private VagaRepository repository;

    @GetMapping
    public List<Vaga> listarTodas() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Vaga> buscarPorId(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Vaga> criar(@RequestBody Vaga vaga, HttpServletRequest request) {
        if (!eAdmin(request)) return ResponseEntity.status(403).build();
        return ResponseEntity.ok(repository.save(vaga));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Vaga> atualizar(@PathVariable Long id, @RequestBody Vaga dados,
                                          HttpServletRequest request) {
        if (!eAdmin(request)) return ResponseEntity.status(403).build();
        return repository.findById(id).map(v -> {
            v.setTitulo(dados.getTitulo());
            v.setEmpresa(dados.getEmpresa());
            v.setLocalizacao(dados.getLocalizacao());
            v.setModeloTrabalho(dados.getModeloTrabalho());
            v.setSenioridade(dados.getSenioridade());
            v.setArea(dados.getArea());
            v.setFaixaSalarial(dados.getFaixaSalarial());
            v.setDescricao(dados.getDescricao());
            return ResponseEntity.ok(repository.save(v));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id, HttpServletRequest request) {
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