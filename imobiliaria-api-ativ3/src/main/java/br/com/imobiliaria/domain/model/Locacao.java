package br.com.imobiliaria.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "locacao")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Locacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "id_imovel")
    private Imovel imovel;

    @ManyToOne
    @JoinColumn(name = "id_inquilino")
    private Cliente inquilino;

    private StatusLocacao ativo;

    @Column(name = "data_fim")
    private LocalDate dataFim;

    @Column(name = "data_inicio")
    private LocalDate dataInicio;

    @Column(name = "dia_vencimento")
    private Integer diaVencimento;

    @Column(name = "perc_multa")
    private BigDecimal percMulta;

    @Column(name = "valor_aluguel")
    private BigDecimal valorAluguel;
    private String obs;
}