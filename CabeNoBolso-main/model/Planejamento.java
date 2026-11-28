package model;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
public class Planejamento implements Serializable {
 private List<Participante> participantes;
    private List<Despesa> despesas;

    public Planejamento() {
        participantes = new ArrayList<>();
        despesas = new ArrayList<>();
    }
public void adicionarParticipante(Participante participante) {
    for (Participante p : participantes) {
        if (p.getCodigo() == participante.getCodigo()) {
            throw new IllegalArgumentException("Código já cadastrado.");
        }
    }

    participantes.add(participante);
}
public void adicionarDespesa(Despesa despesa) {
    if (despesa.getParticipantes() == null || despesa.getParticipantes().isEmpty()) {
        throw new IllegalArgumentException("A despesa precisa ter participantes.");
    }

    despesas.add(despesa);
}
public List<Participante> getParticipantes() {
    return participantes;
}

public List<Despesa> getDespesas() {
    return despesas;
}
public void removerDespesa(Despesa despesa) {
    despesas.remove(despesa);
}

public void atualizarDespesa(int indice, Despesa despesa) {
    despesas.set(indice, despesa);
}
}
