package br.com.imobiliaria.api.api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.NoArgsConstructor;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;

@NoArgsConstructor
public class LocacaoDTO {

    private Integer id;

    @NotNull @Valid private ImovelDTO imovel; 
    
    @NotNull @Valid private ClienteDTO inquilino;
                           
    @NotNull private Boolean ativo; 
    
    @FutureOrPresent private LocalDate dataFim;
                           
    @NotNull private LocalDate dataInicio;
    
    @NotNull private @Min(1) @Max(31) Integer diaVencimento;
                           
    @NotNull @DecimalMin("0.0") private BigDecimal percMulta;
                           
    @NotNull @DecimalMin("0.0") private BigDecimal valorAluguel; 
    
    private String obs;

    public LocacaoDTO(Integer id, ImovelDTO imovel, ClienteDTO inquilino, Boolean ativo, LocalDate dataFim, LocalDate dataInicio,
            Integer diaVencimento, BigDecimal percMulta, BigDecimal valorAluguel, String obs) {
        this.id = id;
        this.imovel = imovel;
        this.inquilino = inquilino;
        this.ativo = ativo;
        this.dataFim = dataFim;
        this.dataInicio = dataInicio;
        this.diaVencimento = diaVencimento;
        this.percMulta = percMulta;
        this.valorAluguel = valorAluguel;
        this.obs = obs;
    
    }
    
    public LocacaoDTO(int i, int j, boolean b, LocalDate hoje, LocalDate plusDays, int k, BigDecimal zero,
            BigDecimal valueOf, Object object) {
        //TODO Auto-generated constructor stub
    }

    @AssertTrue(message = "A data de fim deve ser igual ou posterior à data de início.")
    public boolean isPeriodoValido() {
        return dataFim == null || dataInicio == null || !dataFim.isBefore(dataInicio);
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public void setImovel(ImovelDTO imovel) {
        this.imovel = imovel;
    }

    public void setInquilino(ClienteDTO inquilino) {
        this.inquilino = inquilino;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }

    public void setDataFim(LocalDate dataFim) {
        this.dataFim = dataFim;
    }

    public void setDataInicio(LocalDate dataInicio) {
        this.dataInicio = dataInicio;
    }

    public void setDiaVencimento(Integer diaVencimento) {
        this.diaVencimento = diaVencimento;
    }

    public void setPercMulta(BigDecimal percMulta) {
        this.percMulta = percMulta;
    }

    public void setValorAluguel(BigDecimal valorAluguel) {
        this.valorAluguel = valorAluguel;
    }

    public void setObs(String obs) {
        this.obs = obs;
    }

    public Integer getId() {
        return this.id;
    }

    public ImovelDTO getImovel() {
        return this.imovel;
    }

    public ClienteDTO getInquilino() {
        return this.inquilino;
    }

    public Boolean getAtivo() {
        return this.ativo;
    }

    public LocalDate getDataFim() {
        return this.dataFim;
    }

    public LocalDate getDataInicio() {
        return this.dataInicio;
    }

    public Integer getDiaVencimento() {
        return this.diaVencimento;
    }

    public BigDecimal getPercMulta() {
        return this.percMulta;
    }

    public BigDecimal getValorAluguel() {
        return this.valorAluguel;
    }

    public String getObs() {
        return this.obs;
    }

}
