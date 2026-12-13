package br.com.imobiliaria.api.mapper;

import java.util.List;

import org.mapstruct.Mapper;

import br.com.imobiliaria.api.dto.request.ClienteRequest;
import br.com.imobiliaria.api.dto.response.ClienteResponse;
import br.com.imobiliaria.domain.model.Cliente;

@Mapper(componentModel = "spring")
public interface ClienteMapperAdapter {

    Cliente toEntity(ClienteRequest request);
    ClienteResponse toResponse(Cliente cliente);
    List<ClienteResponse> toResponseList(List<Cliente> clientes);
    ClienteRequest toRequest(Cliente cliente);
}
