package br.com.imobiliaria.api.mapper;

import java.util.List;

import org.mapstruct.Mapper;

import br.com.imobiliaria.api.dto.request.LocacaoRequest;
import br.com.imobiliaria.api.dto.response.LocacaoResponse;
import br.com.imobiliaria.domain.model.Locacao;

@Mapper(componentModel = "spring", uses = {ImovelMapperAdapter.class, ClienteMapperAdapter.class})
public interface LocacaoMapperAdapter {

    Locacao toEntity(LocacaoRequest request);

    LocacaoResponse toResponse(Locacao locacao);

    List<LocacaoResponse> toResponseList(List<Locacao> locacoes);

    LocacaoRequest toRequest(Locacao locacao);
}
