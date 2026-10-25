package br.com.imobiliaria.api.mapper;

import java.util.List;

import org.mapstruct.Mapper;

import br.com.imobiliaria.api.dto.request.AluguelRequest;
import br.com.imobiliaria.api.dto.response.AluguelResponse;
import br.com.imobiliaria.domain.model.Aluguel;

@Mapper(componentModel = "spring")
public interface AluguelMapperAdapter {

    Aluguel toEntity(AluguelRequest request);
    AluguelResponse toResponse(Aluguel aluguel);
    List<AluguelResponse> toResponseList(List<Aluguel> alugueis);
    AluguelRequest toRequest(Aluguel aluguel);
}
