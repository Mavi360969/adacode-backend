package com.adacode.repository;

import com.adacode.model.Usuaria;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuariaRepository extends JpaRepository<Usuaria, Long> {
    java.util.Optional<Usuaria> findByEmailIgnoreCase(String email);
    void deleteByEmailIgnoreCase(String email);
}