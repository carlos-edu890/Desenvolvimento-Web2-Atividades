package br.com.imobiliaria.domain.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.imobiliaria.domain.model.Locacao;
import br.com.imobiliaria.domain.model.StatusLocacao;

public interface LocacaoRepository extends JpaRepository<Locacao, Integer> {

    @Query("""
        SELECT l FROM Locacao l
        WHERE l.imovel.id = :imovelId
          AND l.ativo = :ativo
          AND (:ignorarId IS NULL OR l.id <> :ignorarId)
          AND l.dataInicio <= :dataFim
          AND l.dataFim >= :dataInicio
    """)
    List<Locacao> findConflitantes(
        @Param("imovelId") Integer imovelId,
        @Param ("ativo") StatusLocacao ativo,
        @Param("dataInicio") LocalDate dataInicio,
        @Param("dataFim") LocalDate dataFim,
        @Param("ignorarId") Integer ignorarId
    );

    @Query("""
        SELECT l FROM Locacao l
        WHERE l.imovel.id = :imovelId
          AND (l.ativo = :ativo OR l.dataFim >= :dataAtual)
    """)
    List<Locacao> findAtivasOuFuturasPorImovel(
        @Param("imovelId") Integer imovelId,
        @Param("ativo") StatusLocacao ativo,
        @Param("dataAtual") LocalDate dataAtual
    );

    List<Locacao> findByInquilinoId(Integer inquilinoId);
}
