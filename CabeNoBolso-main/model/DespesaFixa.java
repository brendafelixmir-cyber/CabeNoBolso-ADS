package model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class DespesaFixa extends Despesa {

    public DespesaFixa(String descricao, BigDecimal valor,
            List<Participante> participantes) {
        super(descricao, valor, participantes);
    }

    @Override
    public BigDecimal calcularValorPara(Participante participante) {

        if (!getParticipantes().contains(participante)) {
            return BigDecimal.ZERO;
        }

        List<Participante> lista = new ArrayList<>(getParticipantes());

        lista.sort(Comparator.comparingInt(Participante::getCodigo));

        BigDecimal valorTotal = getValor().setScale(2);

        BigDecimal valorEmCentavos = valorTotal
                .movePointRight(2);

        int totalCentavos = valorEmCentavos.intValueExact();

        int quantidade = lista.size();

        int valorBase = totalCentavos / quantidade;

        int resto = totalCentavos % quantidade;

        int posicao = lista.indexOf(participante);

        int centavos = valorBase;

        if (posicao < resto) {
            centavos++;
        }

        return BigDecimal.valueOf(centavos)
                .movePointLeft(2);
    }
}