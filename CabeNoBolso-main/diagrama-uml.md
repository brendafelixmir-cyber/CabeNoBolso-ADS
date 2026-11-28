
# Diagrama UML – CabeNoBolso

```mermaid
classDiagram
    class Main {
        +main(String[] args)
    }

    class TelaPrincipal {
        -Planejamento planejamento
    }

    class Planejamento {
        -List~Participante~ participantes
        -List~Despesa~ despesas
    }

    class Participante {
        -int codigo
        -String nome
        -BigDecimal orcamento
    }

    class Despesa {
        -String descricao
        -BigDecimal valor
    }

    class DespesaFixa {
    }

    class DespesaPorPessoa {
    }

    class ArquivoDados {
        +salvar(Planejamento planejamento)
        +carregar()
    }

    Main --> TelaPrincipal
    TelaPrincipal --> Planejamento
    Planejamento "1" --> "*" Participante
    Planejamento "1" --> "*" Despesa
    Despesa <|-- DespesaFixa
    Despesa <|-- DespesaPorPessoa
    ArquivoDados ..> Planejamento
```

