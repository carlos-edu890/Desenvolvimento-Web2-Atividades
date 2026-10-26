package br.com.imobiliaria.domain.service.conversoes;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import br.com.imobiliaria.api.dto.request.LocacaoRequest;
import br.com.imobiliaria.api.dto.response.LocacaoResponse;
import br.com.imobiliaria.domain.model.Locacao;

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
        locacao.setAtivo(request.ativo());
        locacao.setDataFim(request.dataFim());
        locacao.setDataInicio(request.dataInicio());
        locacao.setDiaVencimento(request.diaVencimento());
        locacao.setPercMulta(request.percMulta());
        //locacao.setValorAluguel(request.valorAluguel());
        locacao.setObs(request.obs());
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


    /* 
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
    } */
}
