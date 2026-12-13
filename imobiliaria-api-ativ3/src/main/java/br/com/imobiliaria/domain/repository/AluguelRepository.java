package br.com.imobiliaria.domain.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.imobiliaria.domain.model.Aluguel;

public interface AluguelRepository extends JpaRepository<Aluguel, Integer> {

    List<Aluguel> findByLocacaoId(Integer locacaoId);
}
