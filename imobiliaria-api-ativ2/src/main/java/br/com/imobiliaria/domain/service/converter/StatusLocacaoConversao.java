package br.com.imobiliaria.domain.service.converter;

import java.util.Arrays;

import br.com.imobiliaria.domain.model.StatusLocacao;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class StatusLocacaoConversao implements AttributeConverter<StatusLocacao, Integer> {
     @Override
    public Integer convertToDatabaseColumn(StatusLocacao status) {
        return status == null ? null : status.getValor();
    }

    @Override
    public StatusLocacao convertToEntityAttribute(Integer codigo) {
        if (codigo == null) return null;
        return Arrays.stream(StatusLocacao.values())
            .filter(s -> s.getValor() == codigo)
            .findFirst()
            .orElseThrow(() -> new IllegalStateException(
                "Código de Status desconhecido no banco: " + codigo));
    }
}
