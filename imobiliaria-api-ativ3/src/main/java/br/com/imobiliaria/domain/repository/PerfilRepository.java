package br.com.imobiliaria.domain.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import br.com.imobiliaria.domain.model.Perfil;

public interface PerfilRepository extends JpaRepository<Perfil, Integer> {
    Optional<Perfil> findByNome(String nome);
}

