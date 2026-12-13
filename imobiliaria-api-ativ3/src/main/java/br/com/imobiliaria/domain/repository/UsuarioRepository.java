package br.com.imobiliaria.domain.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import br.com.imobiliaria.domain.model.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    Optional<Usuario> findByLogin(String login);
    boolean existsByLogin(String login);
    boolean existsByIdAndCliente_Cpf(Integer id, String cpf);
}
