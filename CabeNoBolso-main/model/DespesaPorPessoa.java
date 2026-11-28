package model;
import java.math.BigDecimal;
import java.util.List;
public class DespesaPorPessoa extends Despesa {
    public DespesaPorPessoa(String descricao, BigDecimal valor, List<Participante> participantes) {
        super(descricao, valor, participantes);
    }

    @Override
    public BigDecimal calcularValorPara(Participante participante) {
        if (getParticipantes().contains(participante)) {
            return getValor();
        }

        return BigDecimal.ZERO;
    }

}
