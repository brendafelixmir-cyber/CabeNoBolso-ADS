package model;
import java.io.Serializable;
import java.math.BigDecimal;
public class Participante implements Serializable {
private int codigo;
private String nome;
private BigDecimal orcamento;    
public Participante(int codigo, String nome, BigDecimal orcamento) {
        this.codigo = codigo;
        this.nome = nome;
        this.orcamento = validarOrcamento(orcamento);
    }
public int getCodigo() {
    return codigo;
}

public String getNome() {
    return nome;
}

public BigDecimal getOrcamento() {
    return orcamento;
}

public void setNome(String nome) {
    this.nome = nome;
}

public void setOrcamento(BigDecimal orcamento) {
    this.orcamento = validarOrcamento(orcamento);
}
private BigDecimal validarOrcamento(BigDecimal orcamento) {
    if (orcamento == null || orcamento.compareTo(BigDecimal.ZERO) < 0) {
        throw new IllegalArgumentException("Orçamento inválido.");
    }
    return orcamento;
}
}
