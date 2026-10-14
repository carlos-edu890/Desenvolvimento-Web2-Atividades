package br.com.imobiliaria.api.domain.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.imobiliaria.api.domain.model.Imovel;

public interface ImovelRepository extends JpaRepository<Imovel, Integer> {

    public Optional<Imovel> findByEndereco(String endereco);
}
