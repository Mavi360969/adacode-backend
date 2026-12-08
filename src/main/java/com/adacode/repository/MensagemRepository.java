package com.adacode.repository;

import com.adacode.model.Mensagem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MensagemRepository extends JpaRepository<Mensagem, Long> {
    @Query("""
        select m from Mensagem m
        where (m.remetente.id = :a and m.destinatario.id = :b)
           or (m.remetente.id = :b and m.destinatario.id = :a)
        order by m.enviadoEm asc
        """)
    List<Mensagem> findConversa(@Param("a") Long a, @Param("b") Long b);
}
