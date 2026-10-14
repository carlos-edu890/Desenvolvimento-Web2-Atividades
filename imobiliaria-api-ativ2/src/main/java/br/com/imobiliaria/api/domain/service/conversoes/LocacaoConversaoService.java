package br.com.imobiliaria.api.domain.service.conversoes;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import br.com.imobiliaria.api.api.dto.LocacaoDTO;
import br.com.imobiliaria.api.api.dto.request.LocacaoRequest;
import br.com.imobiliaria.api.api.dto.response.LocacaoResponse;
import br.com.imobiliaria.api.domain.model.Locacao;

@Service
public class LocacaoConversaoService {

    private final ImovelConversaoService imovelConversaoService;
    private final ClienteConversaoService clienteConversaoService;

    public LocacaoConversaoService(ImovelConversaoService imovelConversaoService,
                                   ClienteConversaoService clienteConversaoService) {
        this.imovelConversaoService = imovelConversaoService;
        this.clienteConversaoService = clienteConversaoService;
    }

    public Locacao toEntity(LocacaoRequest request) {
        if (request == null) return null;
        Locacao locacao = new Locacao();
        locacao.setAtivo(request.getAtivo());
        locacao.setDataFim(request.getDataFim());
        locacao.setDataInicio(request.getDataInicio());
        locacao.setDiaVencimento(request.getDiaVencimento());
        locacao.setPercMulta(request.getPercMulta());
        locacao.setValorAluguel(request.getValorAluguel());
        locacao.setObs(request.getObs());
        return locacao;
    }

    public LocacaoResponse toResponse(Locacao locacao) {
        if (locacao == null) return null;
        return new LocacaoResponse(
            locacao.getId(),
            imovelConversaoService.toResponse(locacao.getImovel()),
            clienteConversaoService.toResponse(locacao.getInquilino()),
            locacao.getAtivo(),
            locacao.getDataFim(),
            locacao.getDataInicio(),
            locacao.getDiaVencimento(),
            locacao.getPercMulta(),
            locacao.getValorAluguel(),
            locacao.getObs()
        );
    }

    public List<LocacaoResponse> toResponseList(List<Locacao> locacoes) {
        if (locacoes == null) return List.of();
        return locacoes.stream().map(this::toResponse).collect(Collectors.toList());
    }

    public LocacaoRequest toRequest(Locacao locacao) {
        if (locacao == null) return null;
        return new LocacaoRequest(
            imovelConversaoService.toRequest(locacao.getImovel()),
            clienteConversaoService.toRequest(locacao.getInquilino()),
            locacao.getAtivo(),
            locacao.getDataFim(),
            locacao.getDataInicio(),
            locacao.getDiaVencimento(),
            locacao.getPercMulta(),
            locacao.getValorAluguel(),
            locacao.getObs()
        );
    }

    public Locacao toEntityFromDTO(LocacaoDTO dto) {
        if (dto == null) return null;
        Locacao locacao = new Locacao();
        locacao.setId(dto.getId());
        locacao.setImovel(imovelConversaoService.toEntityFromDTO(dto.getImovel()));
        locacao.setInquilino(clienteConversaoService.toEntityFromDTO(dto.getInquilino()));
        locacao.setAtivo(dto.getAtivo());
        locacao.setDataFim(dto.getDataFim());
        locacao.setDataInicio(dto.getDataInicio());
        locacao.setDiaVencimento(dto.getDiaVencimento());
        locacao.setPercMulta(dto.getPercMulta());
        locacao.setValorAluguel(dto.getValorAluguel());
        locacao.setObs(dto.getObs());
        return locacao;
    }

    public LocacaoDTO toDTO(Locacao locacao) {
        if (locacao == null) return null;
        return new LocacaoDTO(
            locacao.getId(),
            imovelConversaoService.toDTO(locacao.getImovel()),
            clienteConversaoService.toDTO(locacao.getInquilino()),
            locacao.getAtivo(),
            locacao.getDataFim(),
            locacao.getDataInicio(),
            locacao.getDiaVencimento(),
            locacao.getPercMulta(),
            locacao.getValorAluguel(),
            locacao.getObs()
        );
    }
}
