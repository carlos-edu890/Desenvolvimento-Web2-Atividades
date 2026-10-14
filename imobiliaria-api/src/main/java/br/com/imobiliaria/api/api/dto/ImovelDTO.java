package br.com.imobiliaria.api.api.dto;

import java.math.BigDecimal;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@AllArgsConstructor 
@NoArgsConstructor 
public class ImovelDTO { 

    private Integer id;

    @NotBlank @Size(max = 50) private String tipoImovel;
                          
    @NotBlank @Size(max = 255) private String endereco;
                          
    @NotBlank @Size(max = 10) private String cep; 
    
    @NotNull @Min(0) private Integer dormitorios;
                          
    @NotNull @Min(0) private Integer banheiros; 
    
    @NotNull @Min(0) private Integer suites;
                          
    @NotNull @Min(1) private Integer metragem;
                          
    @NotNull @DecimalMin("0.0") private BigDecimal valorAluguelSug;
    
    private String obs;

    public ImovelDTO(String tipoImovel, String endereco, String cep, Integer dormitorios, Integer banheiros, Integer suites, Integer metragem, BigDecimal valorAluguelSug, String obs) {
        this.tipoImovel = tipoImovel;
        this.endereco = endereco;
        this.cep = cep;
        this.dormitorios = dormitorios;
        this.banheiros = banheiros;
        this.suites = suites;
        this.metragem = metragem;
        this.valorAluguelSug = valorAluguelSug;
        this.obs = obs;
    }

    public Integer setId(Integer id) {
        return this.id = id;
    }

    public Integer getId() {
        return id;
    }

    public String getTipoImovel() {
        return tipoImovel;
    }

    public String getEndereco() {
        return endereco;
    }

    public String getCep() {
        return cep;
    }

    public Integer getDormitorios() {
        return dormitorios;
    }

    public Integer getBanheiros() {
        return banheiros;
    }

    public Integer getSuites() {
        return suites;
    }

    public Integer getMetragem() {
        return metragem;
    }

    public BigDecimal getValorAluguelSug() {
        return valorAluguelSug;
    }

    public String getObs() {
        return obs;
    }

}
