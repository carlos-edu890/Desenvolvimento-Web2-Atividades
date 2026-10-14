package br.com.imobiliaria.api.domain.service.conversoes;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import br.com.imobiliaria.api.api.dto.ImovelDTO;
import br.com.imobiliaria.api.api.dto.request.ImovelRequest;
import br.com.imobiliaria.api.api.dto.response.ImovelResponse;
import br.com.imobiliaria.api.domain.model.Imovel;

@Service
public class ImovelConversaoService {

    public Imovel toEntity(ImovelRequest request) {
        if (request == null) return null;
        Imovel imovel = new Imovel();
        imovel.setTipoImovel(request.getTipoImovel());
        imovel.setEndereco(request.getEndereco());
        imovel.setCep(request.getCep());
        imovel.setDormitorios(request.getDormitorios());
        imovel.setBanheiros(request.getBanheiros());
        imovel.setSuites(request.getSuites());
        imovel.setMetragem(request.getMetragem());
        imovel.setValorAluguelSug(request.getValorAluguelSug());
        imovel.setObs(request.getObs());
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

    public Imovel toEntityFromDTO(ImovelDTO dto) {
        if (dto == null) return null;
        return new Imovel(
            dto.getId(),
            dto.getTipoImovel(),
            dto.getEndereco(),
            dto.getCep(),
            dto.getDormitorios(),
            dto.getBanheiros(),
            dto.getSuites(),
            dto.getMetragem(),
            dto.getValorAluguelSug(),
            dto.getObs()
        );
    }

    public ImovelDTO toDTO(Imovel imovel) {
        if (imovel == null) return null;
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
}
