package com.adacode.repository;

import com.adacode.model.Conexao;
import com.adacode.model.Usuaria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ConexaoRepository extends JpaRepository<Conexao, Long> {
    Optional<Conexao> findBySolicitanteAndDestinatario(Usuaria solicitante, Usuaria destinatario);

    @Query("select c from Conexao c where c.solicitante.id = :usuarioId or c.destinatario.id = :usuarioId")
    List<Conexao> findTodasDoUsuario(@Param("usuarioId") Long usuarioId);
}
