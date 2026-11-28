
package view;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import model.Participante;
import model.Planejamento;
import model.ArquivoDados;
import model.Despesa;
import model.DespesaFixa;
import model.DespesaPorPessoa;

public class TelaPrincipal extends JFrame {

    private Planejamento planejamento;

    public TelaPrincipal() {

        planejamento = ArquivoDados.carregar();

        setTitle("Cabe no Bolso - Planejador de Despesas");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JLabel titulo = new JLabel("Cabe no Bolso", JLabel.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 26));

        JLabel subtitulo = new JLabel(
                "Planejador de despesas compartilhadas",
                JLabel.CENTER
        );

        JButton botaoParticipantes = new JButton("Participantes");
        JButton botaoDespesas = new JButton("Despesas");
        JButton botaoResumo = new JButton("Resumo");
        JButton botaoEditarParticipante = new JButton("Editar participante");

        botaoParticipantes.addActionListener(e -> cadastrarParticipante());
        botaoDespesas.addActionListener(e -> cadastrarDespesa());
        botaoResumo.addActionListener(e -> mostrarResumo());
        botaoEditarParticipante.addActionListener(e -> editarParticipante());
        JButton botaoExcluir = new JButton("Excluir despesa");
        botaoExcluir.addActionListener(e -> excluirDespesa());
        JButton botaoEditar = new JButton("Editar despesa");
        botaoEditar.addActionListener(e -> editarDespesa());

        JPanel painel = new JPanel();
    
        painel.setLayout(new GridLayout(6, 1, 10, 10));

        painel.add(botaoParticipantes);
        painel.add(botaoDespesas);
        painel.add(botaoResumo);
        painel.add(botaoEditarParticipante);
        painel.add(botaoExcluir);
        painel.add(botaoEditar);
        
        setLayout(new BorderLayout(10, 20));

        add(titulo, BorderLayout.NORTH);
        add(subtitulo, BorderLayout.CENTER);
        add(painel, BorderLayout.SOUTH);
    }

    private void cadastrarParticipante() {

        try {
            String codigoTexto = JOptionPane.showInputDialog(
                    this, "Digite o código do participante:");

            if (codigoTexto == null) return;

            String nome = JOptionPane.showInputDialog(
                    this, "Digite o nome do participante:");

            if (nome == null) return;

            String orcamentoTexto = JOptionPane.showInputDialog(
                    this, "Digite o orçamento:");

            if (orcamentoTexto == null) return;

            if (nome.trim().isEmpty() || codigoTexto.trim().isEmpty()
                    || orcamentoTexto.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Preencha todos os campos.");
                return;
            }

            int codigo = Integer.parseInt(codigoTexto);

            BigDecimal orcamento = new BigDecimal(
                    orcamentoTexto.replace(",", "."));

            Participante participante = new Participante(
                    codigo, nome, orcamento);

            planejamento.adicionarParticipante(participante);
            ArquivoDados.salvar(planejamento);

            JOptionPane.showMessageDialog(this,
                    "Participante cadastrado com sucesso!");

        } catch (NumberFormatException erro) {
            JOptionPane.showMessageDialog(this,
                    "Digite números válidos para código e orçamento.");

        } catch (IllegalArgumentException erro) {
            JOptionPane.showMessageDialog(this, erro.getMessage());
        }
    }

    private void cadastrarDespesa() {

        try {
            if (planejamento.getParticipantes().isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Cadastre participantes primeiro.");
                return;
            }

            String descricao = JOptionPane.showInputDialog(
                    this, "Digite a descrição da despesa:");

            if (descricao == null) return;

            String valorTexto = JOptionPane.showInputDialog(
                    this, "Digite o valor da despesa:");

            if (valorTexto == null) return;

            if (descricao.trim().isEmpty() || valorTexto.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Preencha todos os campos.");
                return;
            }

            BigDecimal valor = new BigDecimal(
                    valorTexto.replace(",", "."));

            if (valor.compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(this,
                        "O valor precisa ser maior que zero.");
                return;
            }

            String[] tipos = {"Fixa", "Por pessoa"};

            String tipo = (String) JOptionPane.showInputDialog(
                    this,
                    "Escolha o tipo de despesa:",
                    "Tipo de despesa",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    tipos,
                    tipos[0]);

            if (tipo == null) return;

            StringBuilder lista = new StringBuilder(
                    "Participantes cadastrados:\n");

            for (Participante p : planejamento.getParticipantes()) {
                lista.append(p.getCodigo())
                     .append(" - ")
                     .append(p.getNome())
                     .append("\n");
            }

            lista.append("\nDigite os códigos separados por vírgula.");

            String codigos = JOptionPane.showInputDialog(
                    this, lista.toString());

            if (codigos == null || codigos.trim().isEmpty()) return;

            List<Participante> selecionados = new ArrayList<>();

            String[] numeros = codigos.split(",");

            for (String numero : numeros) {

                int codigo = Integer.parseInt(numero.trim());

                Participante encontrado = null;

                for (Participante p : planejamento.getParticipantes()) {
                    if (p.getCodigo() == codigo) {
                        encontrado = p;
                        break;
                    }
                }

                if (encontrado == null) {
                    JOptionPane.showMessageDialog(this,
                            "Não existe participante com código " + codigo);
                    return;
                }

                if (selecionados.contains(encontrado)) {
                    JOptionPane.showMessageDialog(this,
                            "Não repita o código de um participante.");
                    return;
                }

                selecionados.add(encontrado);
            }

            Despesa despesa;

            if (tipo.equals("Fixa")) {
                despesa = new DespesaFixa(
                        descricao, valor, selecionados);
            } else {
                despesa = new DespesaPorPessoa(
                        descricao, valor, selecionados);
            }

            planejamento.adicionarDespesa(despesa);
            ArquivoDados.salvar(planejamento);

            JOptionPane.showMessageDialog(this,
                    "Despesa cadastrada com sucesso!");

        } catch (NumberFormatException erro) {
            JOptionPane.showMessageDialog(this,
                    "Confira os números digitados.");

        } catch (IllegalArgumentException erro) {
            JOptionPane.showMessageDialog(this, erro.getMessage());
        }
    }
        private void mostrarResumo() {

        if (planejamento.getParticipantes().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Cadastre participantes primeiro.");
            return;
        }

        StringBuilder resumo = new StringBuilder();
        BigDecimal totalGeral = BigDecimal.ZERO;

        resumo.append("RESUMO DAS DESPESAS\n\n");

        for (Participante p : planejamento.getParticipantes()) {

            BigDecimal totalPessoa = BigDecimal.ZERO;

            resumo.append("Participante: ")
                    .append(p.getNome())
                    .append("\n");

            for (Despesa d : planejamento.getDespesas()) {
                BigDecimal valor = d.calcularValorPara(p);
                totalPessoa = totalPessoa.add(valor);
            }

            totalGeral = totalGeral.add(totalPessoa);

            resumo.append("Total gasto: R$ ")
                    .append(totalPessoa.setScale(2,
                            java.math.RoundingMode.HALF_UP))
                    .append("\n");

            resumo.append("Orçamento: R$ ")
                    .append(p.getOrcamento())
                    .append("\n");

            if (totalPessoa.compareTo(p.getOrcamento()) > 0) {
                resumo.append("Situação: Orçamento ultrapassado\n\n");
            } else {
                resumo.append("Situação: Dentro do orçamento\n\n");
            }
        }

        resumo.append("-------------------------\n");
        resumo.append("Total geral: R$ ")
                .append(totalGeral.setScale(2,
                        java.math.RoundingMode.HALF_UP));

        JTextArea area = new JTextArea(resumo.toString());
        area.setEditable(false);
        area.setFont(new Font("Arial", Font.PLAIN, 14));

        JOptionPane.showMessageDialog(this,
                new JScrollPane(area),
                "Resumo das despesas",
                JOptionPane.INFORMATION_MESSAGE);
    }
    private void excluirDespesa() {

    if (planejamento.getDespesas().isEmpty()) {
        JOptionPane.showMessageDialog(this,
                "Não existem despesas cadastradas.");
        return;
    }

    String[] opcoes = new String[planejamento.getDespesas().size()];

    for (int i = 0; i < opcoes.length; i++) {
        Despesa d = planejamento.getDespesas().get(i);

        opcoes[i] = d.getDescricao() + " - R$ " + d.getValor();
    }

    String escolha = (String) JOptionPane.showInputDialog(
            this,
            "Escolha a despesa que deseja excluir:",
            "Excluir despesa",
            JOptionPane.QUESTION_MESSAGE,
            null,
            opcoes,
            opcoes[0]);

    if (escolha == null) return;

    int indice = -1;

    for (int i = 0; i < opcoes.length; i++) {
        if (opcoes[i].equals(escolha)) {
            indice = i;
            break;
        }
    }

    if (indice >= 0) {
        Despesa despesa = planejamento.getDespesas().get(indice);

        planejamento.removerDespesa(despesa);
        ArquivoDados.salvar(planejamento);

        JOptionPane.showMessageDialog(this,
                "Despesa excluída com sucesso!");
    }
}
private void editarDespesa() {

    if (planejamento.getDespesas().isEmpty()) {
        JOptionPane.showMessageDialog(this,
                "Não existem despesas cadastradas.");
        return;
    }

    String[] opcoes = new String[planejamento.getDespesas().size()];

    for (int i = 0; i < opcoes.length; i++) {
        Despesa d = planejamento.getDespesas().get(i);
        opcoes[i] = d.getDescricao() + " - R$ " + d.getValor();
    }

    String escolha = (String) JOptionPane.showInputDialog(
            this, "Escolha a despesa:",
            "Editar despesa",
            JOptionPane.QUESTION_MESSAGE,
            null, opcoes, opcoes[0]);

    if (escolha == null) return;

    int indice = -1;

    for (int i = 0; i < opcoes.length; i++) {
        if (opcoes[i].equals(escolha)) {
            indice = i;
            break;
        }
    }

    if (indice == -1) return;

    Despesa antiga = planejamento.getDespesas().get(indice);

    String descricao = JOptionPane.showInputDialog(
            this, "Nova descrição:", antiga.getDescricao());

    if (descricao == null || descricao.trim().isEmpty()) return;

    String valorTexto = JOptionPane.showInputDialog(
            this, "Novo valor:", antiga.getValor());

    if (valorTexto == null || valorTexto.trim().isEmpty()) return;

    try {
        BigDecimal valor = new BigDecimal(
                valorTexto.replace(",", "."));

        if (valor.compareTo(BigDecimal.ZERO) <= 0) {
            JOptionPane.showMessageDialog(this,
                    "O valor precisa ser maior que zero.");
            return;
        }

        Despesa nova;

        if (antiga instanceof DespesaFixa) {
            nova = new DespesaFixa(
                    descricao, valor, antiga.getParticipantes());
        } else {
            nova = new DespesaPorPessoa(
                    descricao, valor, antiga.getParticipantes());
        }

        planejamento.atualizarDespesa(indice, nova);
        ArquivoDados.salvar(planejamento);

        JOptionPane.showMessageDialog(this,
                "Despesa editada com sucesso!");

    } catch (NumberFormatException erro) {
        JOptionPane.showMessageDialog(this,
                "Digite um valor numérico válido.");
    }
}

private void editarParticipante() {
    if (planejamento.getParticipantes().isEmpty()) {
        JOptionPane.showMessageDialog(this, "Não existem participantes cadastrados.");
        return;
    }

    String[] opcoes = new String[planejamento.getParticipantes().size()];

    for (int i = 0; i < opcoes.length; i++) {
        Participante p = planejamento.getParticipantes().get(i);
        opcoes[i] = p.getCodigo() + " - " + p.getNome();
    }

    String escolha = (String) JOptionPane.showInputDialog(
        this,
        "Escolha o participante:",
        "Editar participante",
        JOptionPane.QUESTION_MESSAGE,
        null,
        opcoes,
        opcoes[0]
    );

    if (escolha == null) {
        return;
    }

    int indice = -1;

    for (int i = 0; i < opcoes.length; i++) {
        if (opcoes[i].equals(escolha)) {
            indice = i;
            break;
        }
    }

    if (indice == -1) {
        return;
    }

    Participante participante = planejamento.getParticipantes().get(indice);

    String nome = JOptionPane.showInputDialog(
        this, "Digite o novo nome:", participante.getNome()
    );

    if (nome == null) {
        return;
    }

    if (nome.trim().isEmpty()) {
        JOptionPane.showMessageDialog(this, "O nome não pode ficar vazio.");
        return;
    }

    String textoOrcamento = JOptionPane.showInputDialog(
        this, "Digite o novo orçamento:", participante.getOrcamento()
    );

    if (textoOrcamento == null || textoOrcamento.trim().isEmpty()) {
        return;
    }

    try {
        BigDecimal novoOrcamento = new BigDecimal(
            textoOrcamento.replace(",", ".")
        );

        if (novoOrcamento.compareTo(BigDecimal.ZERO) < 0) {
            JOptionPane.showMessageDialog(this, "O orçamento não pode ser negativo.");
            return;
        }

        participante.setNome(nome.trim());
        participante.setOrcamento(novoOrcamento);

        ArquivoDados.salvar(planejamento);

        JOptionPane.showMessageDialog(this, "Participante atualizado com sucesso!");

    } catch (NumberFormatException erro) {
        JOptionPane.showMessageDialog(this, "Digite um orçamento válido.");
    } catch (IllegalArgumentException erro) {
        JOptionPane.showMessageDialog(this, erro.getMessage());
    }
}

}
