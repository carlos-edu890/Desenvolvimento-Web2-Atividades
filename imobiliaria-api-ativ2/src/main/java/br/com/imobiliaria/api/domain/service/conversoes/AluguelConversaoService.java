package br.com.imobiliaria.api.domain.service.conversoes;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import br.com.imobiliaria.api.api.dto.request.AluguelRequest;
import br.com.imobiliaria.api.api.dto.response.AluguelResponse;
import br.com.imobiliaria.api.domain.model.Aluguel;

@Service
public class AluguelConversaoService {

    public Aluguel toEntity(AluguelRequest request) {
        if (request == null) return null;
        Aluguel aluguel = new Aluguel();
        aluguel.setDtVencimento(request.getDtVencimento());
        aluguel.setValorPago(request.getValorPago());
        aluguel.setObs(request.getObs());
        return aluguel;
    }

    public AluguelResponse toResponse(Aluguel aluguel) {
        if (aluguel == null) return null;
        Integer locacaoId = aluguel.getLocacao() != null ? aluguel.getLocacao().getId() : null;
        return new AluguelResponse(
            aluguel.getId(),
            locacaoId,
            aluguel.getDtVencimento(),
            aluguel.getValorPago(),
            aluguel.getObs()
        );
    }

    public List<AluguelResponse> toResponseList(List<Aluguel> alugueis) {
        if (alugueis == null) return List.of();
        return alugueis.stream().map(this::toResponse).collect(Collectors.toList());
    }

    public AluguelRequest toRequest(Aluguel aluguel) {
        if (aluguel == null) return null;
        Integer locacaoId = aluguel.getLocacao() != null ? aluguel.getLocacao().getId() : null;
        return new AluguelRequest(
            locacaoId,
            aluguel.getDtVencimento(),
            aluguel.getValorPago(),
            aluguel.getObs()
        );
    }
}
