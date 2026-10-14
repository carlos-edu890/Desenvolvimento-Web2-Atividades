package br.com.imobiliaria.api.domain.model;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "imoveis")
@Getter
@Setter
@NoArgsConstructor
public class Imovel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "tipo_imovel")
    private String tipoImovel;

    private String endereco;
    private String cep;
    private Integer dormitorios;
    private Integer banheiros;
    private Integer suites;
    private Integer metragem;

    @Column(name = "valor_aluguel_sug")
    private BigDecimal valorAluguelSug;

    private String obs;

    public Imovel(Integer id, String tipoImovel, String endereco, String cep, Integer dormitorios, Integer banheiros, Integer suites, Integer metragem, BigDecimal valorAluguelSug, String obs) {
        this.id = id;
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
}