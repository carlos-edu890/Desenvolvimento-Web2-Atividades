package br.com.imobiliaria.api.domain.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import br.com.imobiliaria.api.api.dto.ClienteDTO;
import br.com.imobiliaria.api.api.dto.ImovelDTO;
import br.com.imobiliaria.api.api.dto.LocacaoDTO;
import br.com.imobiliaria.api.api.dto.request.AluguelRequest;
import br.com.imobiliaria.api.api.dto.request.ClienteRequest;
import br.com.imobiliaria.api.api.dto.request.ImovelRequest;
import br.com.imobiliaria.api.api.dto.request.LocacaoRequest;
import br.com.imobiliaria.api.api.dto.response.AluguelResponse;
import br.com.imobiliaria.api.api.dto.response.ClienteResponse;
import br.com.imobiliaria.api.api.dto.response.ImovelResponse;
import br.com.imobiliaria.api.api.dto.response.LocacaoResponse;
import br.com.imobiliaria.api.domain.model.Aluguel;
import br.com.imobiliaria.api.domain.model.Cliente;
import br.com.imobiliaria.api.domain.model.Imovel;
import br.com.imobiliaria.api.domain.model.Locacao;

@Service
public class ConversaoService {

    // ================= CLIENTE =================

    public Cliente toClienteEntity(ClienteRequest request) {
        if (request == null) return null;
        Cliente cliente = new Cliente();
        cliente.setNomeCliente(request.getNomeCliente());
        cliente.setCpf(request.getCpf());
        cliente.setTelefone(request.getTelefone());
        cliente.setEmail(request.getEmail());
        cliente.setDtNascimento(request.getDtNascimento());
        return cliente;
    }

    public ClienteResponse toClienteResponse(Cliente cliente) {
        if (cliente == null) return null;
        return new ClienteResponse(
            cliente.getId(),
            cliente.getNomeCliente(),
            cliente.getCpf(),
            cliente.getTelefone(),
            cliente.getEmail(),
            cliente.getDtNascimento()
        );
    }

    public List<ClienteResponse> toClienteResponseList(List<Cliente> clientes) {
        if (clientes == null) return List.of();
        return clientes.stream().map(this::toClienteResponse).collect(Collectors.toList());
    }

    public ClienteRequest toClienteRequest(Cliente cliente) {
        if (cliente == null) return null;
        return new ClienteRequest(
            cliente.getNomeCliente(),
            cliente.getCpf(),
            cliente.getTelefone(),
            cliente.getEmail(),
            cliente.getDtNascimento()
        );
    }

    public Cliente toClienteEntityFromDTO(ClienteDTO dto) {
        if (dto == null) return null;
        return new Cliente(
            dto.getId(),
            dto.getNomeCliente(),
            dto.getCpf(),
            dto.getTelefone(),
            dto.getEmail(),
            dto.getDtNascimento()
        );
    }

    public ClienteDTO toClienteDTO(Cliente cliente) {
        if (cliente == null) return null;
        return new ClienteDTO(
            cliente.getId(),
            cliente.getNomeCliente(),
            cliente.getCpf(),
            cliente.getTelefone(),
            cliente.getEmail(),
            cliente.getDtNascimento()
        );
    }

    // ================= IMOVEL =================

    public Imovel toImovelEntity(ImovelRequest request) {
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

    public ImovelResponse toImovelResponse(Imovel imovel) {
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

    public List<ImovelResponse> toImovelResponseList(List<Imovel> imoveis) {
        if (imoveis == null) return List.of();
        return imoveis.stream().map(this::toImovelResponse).collect(Collectors.toList());
    }

    public ImovelRequest toImovelRequest(Imovel imovel) {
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

    public Imovel toImovelEntityFromDTO(ImovelDTO dto) {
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

    public ImovelDTO toImovelDTO(Imovel imovel) {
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

    // ================= LOCACAO =================

    public Locacao toLocacaoEntity(LocacaoRequest request) {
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

    public LocacaoResponse toLocacaoResponse(Locacao locacao) {
        if (locacao == null) return null;
        return new LocacaoResponse(
            locacao.getId(),
            toImovelResponse(locacao.getImovel()),
            toClienteResponse(locacao.getInquilino()),
            locacao.getAtivo(),
            locacao.getDataFim(),
            locacao.getDataInicio(),
            locacao.getDiaVencimento(),
            locacao.getPercMulta(),
            locacao.getValorAluguel(),
            locacao.getObs()
        );
    }

    public List<LocacaoResponse> toLocacaoResponseList(List<Locacao> locacoes) {
        if (locacoes == null) return List.of();
        return locacoes.stream().map(this::toLocacaoResponse).collect(Collectors.toList());
    }

    public LocacaoRequest toLocacaoRequest(Locacao locacao) {
        if (locacao == null) return null;
        return new LocacaoRequest(
            toImovelRequest(locacao.getImovel()),
            toClienteRequest(locacao.getInquilino()),
            locacao.getAtivo(),
            locacao.getDataFim(),
            locacao.getDataInicio(),
            locacao.getDiaVencimento(),
            locacao.getPercMulta(),
            locacao.getValorAluguel(),
            locacao.getObs()
        );
    }

    public Locacao toLocacaoEntityFromDTO(LocacaoDTO dto) {
        if (dto == null) return null;
        Locacao locacao = new Locacao();
        locacao.setId(dto.getId());
        locacao.setImovel(toImovelEntityFromDTO(dto.getImovel()));
        locacao.setInquilino(toClienteEntityFromDTO(dto.getInquilino()));
        locacao.setAtivo(dto.getAtivo());
        locacao.setDataFim(dto.getDataFim());
        locacao.setDataInicio(dto.getDataInicio());
        locacao.setDiaVencimento(dto.getDiaVencimento());
        locacao.setPercMulta(dto.getPercMulta());
        locacao.setValorAluguel(dto.getValorAluguel());
        locacao.setObs(dto.getObs());
        return locacao;
    }

    public LocacaoDTO toLocacaoDTO(Locacao locacao) {
        if (locacao == null) return null;
        return new LocacaoDTO(
            locacao.getId(),
            toImovelDTO(locacao.getImovel()),
            toClienteDTO(locacao.getInquilino()),
            locacao.getAtivo(),
            locacao.getDataFim(),
            locacao.getDataInicio(),
            locacao.getDiaVencimento(),
            locacao.getPercMulta(),
            locacao.getValorAluguel(),
            locacao.getObs()
        );
    }

    // ================= ALUGUEL =================

    public Aluguel toAluguelEntity(AluguelRequest request) {
        if (request == null) return null;
        Aluguel aluguel = new Aluguel();
        aluguel.setDtVencimento(request.getDtVencimento());
        aluguel.setValorPago(request.getValorPago());
        aluguel.setObs(request.getObs());
        return aluguel;
    }

    public AluguelResponse toAluguelResponse(Aluguel aluguel) {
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

    public List<AluguelResponse> toAluguelResponseList(List<Aluguel> alugueis) {
        if (alugueis == null) return List.of();
        return alugueis.stream().map(this::toAluguelResponse).collect(Collectors.toList());
    }

    public AluguelRequest toAluguelRequest(Aluguel aluguel) {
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
