package br.com.imobiliaria.api.domain.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.imobiliaria.api.domain.model.Cliente;

public interface ClienteRepository extends JpaRepository<Cliente, Integer> {

    public Optional<Cliente> findByCpf(String cpf);
}
