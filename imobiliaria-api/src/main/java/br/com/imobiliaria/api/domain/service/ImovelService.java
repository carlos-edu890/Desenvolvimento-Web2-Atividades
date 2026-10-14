package br.com.imobiliaria.api.domain.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.imobiliaria.api.domain.model.Imovel;
import br.com.imobiliaria.api.domain.repository.ImovelRepository;
import br.com.imobiliaria.api.api.dto.ImovelDTO;
import br.com.imobiliaria.api.domain.exception.EntidadeNaoEncontradaException;

@Service
public class ImovelService {

    private final ImovelRepository imovelRepository;

    public ImovelService(ImovelRepository imovelRepository) {
        this.imovelRepository = imovelRepository;
    }

    public List<Imovel> listar() {
        return imovelRepository.findAll();
    }

    public Imovel buscarPorId(Integer id) {
        return imovelRepository.findById(id).orElseThrow(() ->
            new EntidadeNaoEncontradaException("Imovel de id " + id + " nao foi encontrado."));
    }

    public ImovelDTO buscarPorEndereco(ImovelDTO imovelDTO) {
        Imovel imovel = imovelRepository.findByEndereco(imovelDTO.getEndereco()).orElseThrow(() ->
            new EntidadeNaoEncontradaException("Imovel de endereco " + imovelDTO.getEndereco() + " nao foi encontrado."));
        return toDTO(imovel);
    }

    @Transactional
    public Imovel salvar(ImovelDTO imovelDTO) {

        Imovel imovel = toEntity(imovelDTO);

        return imovelRepository.save(imovel);
    }

    @Transactional
    public Imovel atualizar(Integer id, ImovelDTO imovelDTO) {
        buscarPorId(id);
        imovelDTO.setId(id);
        return salvar(imovelDTO);
    }

    @Transactional
    public void excluir(Integer id) {
        imovelRepository.delete(buscarPorId(id));
    }

    public boolean existeId(Integer id) {
        return imovelRepository.existsById(id);
    }

    private Imovel toEntity(ImovelDTO imovelDTO) {
        return new Imovel(
            imovelDTO.getId(),
            imovelDTO.getTipoImovel(),
            imovelDTO.getEndereco(),
            imovelDTO.getCep(),
            imovelDTO.getDormitorios(),
            imovelDTO.getBanheiros(),
            imovelDTO.getSuites(),
            imovelDTO.getMetragem(),
            imovelDTO.getValorAluguelSug(),
            imovelDTO.getObs()
        );
    }

    private ImovelDTO toDTO(Imovel imovel) {
        return new ImovelDTO(
            imovel.getId(),
            imovel.getTipoImovel(),
            imovel.getEndereco(),
            imovel.getCep(),
            imovel.getDormitorios(),
            imovel.getBanheiros(),
            imovel.getSuites(),
            imovel.getMetragem(),
            imovel.getValorAluguelSug(),
            imovel.getObs()
        );
    }

    public Imovel toEntityFromDTO(ImovelDTO imovelDTO) {
        return toEntity(imovelDTO);
    }
}
