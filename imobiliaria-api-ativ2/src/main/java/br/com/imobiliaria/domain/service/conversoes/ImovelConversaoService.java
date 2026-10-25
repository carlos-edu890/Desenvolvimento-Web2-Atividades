package br.com.imobiliaria.domain.service.conversoes;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import br.com.imobiliaria.api.dto.request.ImovelFiltroRequest;
import br.com.imobiliaria.api.dto.request.ImovelRequest;
import br.com.imobiliaria.api.dto.response.ImovelResponse;
import br.com.imobiliaria.domain.model.Imovel;

@Service
public class ImovelConversaoService {

    public Imovel toEntity(ImovelRequest request) {
        if (request == null) return null;
        Imovel imovel = new Imovel();
        imovel.setTipoImovel(request.tipoImovel());
        imovel.setEndereco(request.endereco());
        imovel.setCep(request.cep());
        imovel.setDormitorios(request.dormitorios());
        imovel.setBanheiros(request.banheiros());
        imovel.setSuites(request.suites());
        imovel.setMetragem(request.metragem());
        imovel.setValorAluguelSug(request.valorAluguelSug());
        imovel.setObs(request.obs());
        return imovel;
    }

    public Imovel toEntity(ImovelFiltroRequest filtro) {
        if (filtro == null) return null;
        Imovel imovel = new Imovel();
        imovel.setTipoImovel(filtro.tipoImovel());
        imovel.setEndereco(filtro.endereco());
        imovel.setCep(filtro.cep());
        imovel.setDormitorios(filtro.dormitorios());
        imovel.setBanheiros(filtro.banheiros());
        imovel.setSuites(filtro.suites());
        imovel.setMetragem(filtro.metragem());
        imovel.setValorAluguelSug(filtro.valorAluguelSug());
        imovel.setObs(filtro.obs());
        return imovel;
    }

    public ImovelResponse toResponse(Imovel imovel) {
        if (imovel == null) return null;
        return new ImovelResponse(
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

    public List<ImovelResponse> toResponseList(List<Imovel> imoveis) {
        if (imoveis == null) return List.of();
        return imoveis.stream().map(this::toResponse).collect(Collectors.toList());
    }

    public ImovelRequest toRequest(Imovel imovel) {
        if (imovel == null) return null;
        return new ImovelRequest(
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
}
