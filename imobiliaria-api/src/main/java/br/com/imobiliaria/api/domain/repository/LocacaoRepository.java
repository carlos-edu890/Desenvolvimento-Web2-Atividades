package br.com.imobiliaria.api.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.imobiliaria.api.domain.model.Locacao;

public interface LocacaoRepository extends JpaRepository<Locacao, Integer> {
}
