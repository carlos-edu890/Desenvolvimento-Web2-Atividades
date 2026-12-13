package br.com.imobiliaria.domain.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.imobiliaria.api.dto.response.PerfilResponse;
import br.com.imobiliaria.domain.exception.EntidadeNaoEncontradaException;
import br.com.imobiliaria.domain.model.Perfil;
import br.com.imobiliaria.domain.repository.PerfilRepository;

@Service
public class PerfilService {

    private final PerfilRepository perfilRepository;

    public PerfilService(PerfilRepository perfilRepository) {
        this.perfilRepository = perfilRepository;
    }

    public List<PerfilResponse> listar() {
        return perfilRepository.findAll().stream()
                .map(p -> new PerfilResponse(p.getId(), p.getNome()))
                .toList();
    }

    public Perfil buscarPorNome(String nome) {
        String nomeNormalizado = nome.toUpperCase().trim();
        if (nomeNormalizado.startsWith("ROLE_")) {
            nomeNormalizado = nomeNormalizado.substring(5);
        }
        final String finalNome = nomeNormalizado;
        return perfilRepository.findByNome(finalNome)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Perfil não encontrado: " + finalNome));
    }

    @Transactional
    public Perfil buscarOuCriar(String nome) {
        String nomeNormalizado = nome.toUpperCase().trim();
        if (nomeNormalizado.startsWith("ROLE_")) {
            nomeNormalizado = nomeNormalizado.substring(5);
        }
        final String finalNome = nomeNormalizado;
        return perfilRepository.findByNome(finalNome)
                .orElseGet(() -> perfilRepository.save(new Perfil(finalNome)));
    }
}

