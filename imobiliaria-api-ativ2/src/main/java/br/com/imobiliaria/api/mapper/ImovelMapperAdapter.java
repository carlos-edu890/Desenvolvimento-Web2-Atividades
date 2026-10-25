package br.com.imobiliaria.api.mapper;

import java.util.List;

import org.mapstruct.Mapper;

import br.com.imobiliaria.api.dto.request.ImovelFiltroRequest;
import br.com.imobiliaria.api.dto.request.ImovelRequest;
import br.com.imobiliaria.api.dto.response.ImovelResponse;
import br.com.imobiliaria.domain.model.Imovel;

@Mapper(componentModel = "spring")
public interface ImovelMapperAdapter {

    Imovel toEntity(ImovelRequest request);
    Imovel toEntity(ImovelFiltroRequest filtro);
    ImovelResponse toResponse(Imovel imovel);
    List<ImovelResponse> toResponseList(List<Imovel> imoveis);
    ImovelRequest toRequest(Imovel imovel);
}
