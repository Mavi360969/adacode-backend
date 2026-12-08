package com.adacode.repository;

import com.adacode.model.Candidatura;
import com.adacode.model.Usuaria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CandidaturaRepository extends JpaRepository<Candidatura, Long> {
    List<Candidatura> findByUsuariaOrderByIdDesc(Usuaria usuaria);
    Optional<Candidatura> findByUsuariaAndVagaExternaId(Usuaria usuaria, String vagaExternaId);
}
