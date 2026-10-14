package br.com.imobiliaria.api.domain.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.imobiliaria.api.domain.model.Aluguel;

public interface AluguelRepository extends JpaRepository<Aluguel, Integer> {

    List<Aluguel> findByLocacaoId(Integer locacaoId);
}
