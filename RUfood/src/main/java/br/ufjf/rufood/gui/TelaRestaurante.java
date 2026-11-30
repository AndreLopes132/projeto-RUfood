// Abel Gomes da Silva - 202535040
// André Silva Lopes - 202576022
// Artur Barcelos Damasceno - 202576038
// Lucas Grassano Dias Gonçalves - 202535026

package br.ufjf.rufood.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import br.ufjf.rufood.exceptions.ValidacaoException;
import br.ufjf.rufood.model.ItemCardapio;
import br.ufjf.rufood.model.Pedido;
import br.ufjf.rufood.model.Restaurante;
import br.ufjf.rufood.model.cupom.Cupom;
import br.ufjf.rufood.model.cupom.CupomPercentual;
import br.ufjf.rufood.model.cupom.CupomValorFixo;

// Tela do Restaurante: aceita ou recusa pedidos, cuida do cardapio e dos cupons
// e configura o funcionamento (aberto/fechado, horario, tipo de comida e limite de pedidos).
public class TelaRestaurante extends TelaUsuario {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final Restaurante restaurante;

    // aba "Pedidos"
    private final DefaultTableModel modeloPedidos =
            criarModelo("Pedido", "Cliente", "Situacao", "Itens (R$)", "Total", "Motoboy");
    private final JTable tabelaPedidos = criarTabela(modeloPedidos);
    private List<Pedido> pedidosNaTabela = new ArrayList<>();

    // aba "Cardapio"
    private final DefaultTableModel modeloCardapio =
            criarModelo("Codigo", "Item", "Secao", "Preco", "Disponivel", "Prato do dia");
    private final JTable tabelaCardapio = criarTabela(modeloCardapio);
    private List<ItemCardapio> itensNaTabela = new ArrayList<>();

    // aba "Cupons"
    private final DefaultTableModel modeloCupons = criarModelo("Codigo", "Desconto", "Validade");
    private final JTable tabelaCupons = criarTabela(modeloCupons);

    // aba "Funcionamento"
    private final JCheckBox aberto = new JCheckBox("Restaurante aberto (recebendo pedidos)");
    private final JTextField campoTipoComida = new JTextField();
    private final JTextField campoHorario = new JTextField();
    private final JTextField campoLimite = new JTextField();
    private final JLabel ocupacao = new JLabel();

    public TelaRestaurante(JanelaPrincipal janela, Restaurante restaurante) {
        super(janela, restaurante);
        this.restaurante = restaurante;

        abas.addTab("Pedidos", criarAbaPedidos());
        abas.addTab("Cardapio", criarAbaCardapio());
        abas.addTab("Cupons", criarAbaCupons());
        abas.addTab("Funcionamento", criarAbaFuncionamento());
        adicionarAbaMeusDados();
    }

    // Aba pedidos

    private JPanel criarAbaPedidos() {
        JButton botaoResumo = new JButton("Ver resumo");
        JButton botaoAceitar = new JButton("Aceitar");
        JButton botaoRecusar = new JButton("Recusar");
        botaoResumo.addActionListener(e -> verResumo());
        botaoAceitar.addActionListener(e -> aceitar());
        botaoRecusar.addActionListener(e -> recusar());
        JPanel aba = abaComTabela(tabelaPedidos, botaoResumo, botaoAceitar, botaoRecusar);
        aba.add(new JLabel("Pedidos aguardando aceite aparecem primeiro."), BorderLayout.NORTH);
        return aba;
    }

    private void atualizarPedidos() {
        pedidosNaTabela = sistema.getPedidosDoUsuario(restaurante);
        modeloPedidos.setRowCount(0);
        for (Pedido p : pedidosNaTabela) {
            modeloPedidos.addRow(new Object[] { p.getID(), p.getCliente().getNome(), p.getSituacao(),
                    dinheiro(p.getSubtotal()), dinheiro(p.getValorTotal()),
                    p.getMotoboy() == null ? "-" : p.getMotoboy().getNomeComNota() }); // nome com a média, ex.: "Ze (4.5)"
        }
    }

    private void verResumo() {
        Pedido pedido = selecionado(tabelaPedidos, pedidosNaTabela);
        if (pedido != null) {
            mensagem(pedido.gerarResumo() + "\n\nEntregar em: " + pedido.getEnderecoEntrega());
        }
    }

    private void aceitar() {
        Pedido pedido = selecionado(tabelaPedidos, pedidosNaTabela);
        if (pedido == null) {
            return;
        }
        try {
            pedido.aceitar(); // a classe Pedido barra mudanças de situação inválidas
            atualizar();
        } catch (ValidacaoException e) {
            aviso(e.getMessage());
        }
    }

    private void recusar() {
        Pedido pedido = selecionado(tabelaPedidos, pedidosNaTabela);
        if (pedido == null) {
            return;
        }
        try {
            pedido.recusar(); // devolve o valor ao saldo do cliente
            mensagem("Pedido recusado. O valor foi devolvido ao cliente.");
            atualizar();
        } catch (ValidacaoException e) {
            aviso(e.getMessage());
        }
    }

    // Aba cardápio

    private JPanel criarAbaCardapio() {
        JButton botaoNovo = new JButton("Novo item");
        JButton botaoEditar = new JButton("Editar");
        JButton botaoRemover = new JButton("Remover");
        JButton botaoDisponivel = new JButton("Disponivel / indisponivel");
        JButton botaoPratoDoDia = new JButton("Marcar / desmarcar prato do dia");
        botaoNovo.addActionListener(e -> novoItem());
        botaoEditar.addActionListener(e -> editarItem());
        botaoRemover.addActionListener(e -> removerItem());
        botaoDisponivel.addActionListener(e -> alternarDisponivel());
        botaoPratoDoDia.addActionListener(e -> alternarPratoDoDia());
        return abaComTabela(tabelaCardapio, botaoNovo, botaoEditar, botaoRemover, botaoDisponivel, botaoPratoDoDia);
    }

    private void atualizarCardapio() {
        itensNaTabela = restaurante.getCardapio();
        modeloCardapio.setRowCount(0);
        for (ItemCardapio item : itensNaTabela) {
            modeloCardapio.addRow(new Object[] { item.getID(), item.getNome(), item.getSecao(),
                    dinheiro(item.getPreco()), item.isItemDisponivel() ? "Sim" : "Nao",
                    item.isEhPratoDoDia() ? "Sim" : "" });
        }
    }

    // Formulário usado para criar e para editar um item. Devolve null se cancelar.
    private String[] formularioItem(String titulo, ItemCardapio atual) {
        JTextField nome = new JTextField(atual == null ? "" : atual.getNome());
        JTextField descricao = new JTextField(atual == null ? "" : atual.getDescricao());
        JTextField preco = new JTextField(atual == null ? "" : String.valueOf(atual.getPreco()));
        JTextField secao = new JTextField(atual == null ? "" : atual.getSecao());
        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("Nome"));
        form.add(nome);
        form.add(new JLabel("Descricao"));
        form.add(descricao);
        form.add(new JLabel("Preco (R$)"));
        form.add(preco);
        form.add(new JLabel("Secao (ex.: Pratos, Bebidas)"));
        form.add(secao);
        int resposta = JOptionPane.showConfirmDialog(this, form, titulo, JOptionPane.OK_CANCEL_OPTION);
        if (resposta != JOptionPane.OK_OPTION) {
            return null;
        }
        return new String[] { nome.getText().trim(), descricao.getText().trim(),
                preco.getText().trim().replace(',', '.'), secao.getText().trim() };
    }

    private void novoItem() {
        String[] dados = formularioItem("Novo item do cardapio", null);
        if (dados == null) {
            return;
        }
        try {
            ItemCardapio item = new ItemCardapio(gerarCodigoItem(), dados[0], dados[1],
                    Double.parseDouble(dados[2]), dados[3]);
            item.itemEstaDisponivel();
            restaurante.adicionarItemCardapio(item); // valida nome, descrição, preço e seção
            atualizar();
        } catch (NumberFormatException e) {
            aviso("O preco deve ser um numero (ex.: 19.90).");
        } catch (ValidacaoException e) {
            aviso(e.getMessage());
        }
    }

    // Gera um código que ainda não existe no cardápio: I1, I2, I3...
    private String gerarCodigoItem() {
        int numero = restaurante.getCardapio().size() + 1;
        while (true) {
            try {
                restaurante.buscarItemCardapio("I" + numero);
                numero++; // já existe, tenta o próximo
            } catch (ValidacaoException naoExiste) {
                return "I" + numero;
            }
        }
    }

    private void editarItem() {
        ItemCardapio item = selecionado(tabelaCardapio, itensNaTabela);
        if (item == null) {
            return;
        }
        String[] dados = formularioItem("Editar item", item);
        if (dados == null) {
            return;
        }
        try {
            restaurante.editarItemCardapio(item.getID(), dados[0], dados[1], Double.parseDouble(dados[2]), dados[3]);
            atualizar();
        } catch (NumberFormatException e) {
            aviso("O preco deve ser um numero (ex.: 19.90).");
        } catch (ValidacaoException e) {
            aviso(e.getMessage());
        }
    }

    private void removerItem() {
        ItemCardapio item = selecionado(tabelaCardapio, itensNaTabela);
        if (item == null) {
            return;
        }
        int resposta = JOptionPane.showConfirmDialog(this, "Remover " + item.getNome() + " do cardapio?",
                "Remover item", JOptionPane.YES_NO_OPTION);
        if (resposta != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            restaurante.removerItemCardapio(item.getID());
            atualizar();
        } catch (ValidacaoException e) {
            aviso(e.getMessage());
        }
    }

    private void alternarDisponivel() {
        ItemCardapio item = selecionado(tabelaCardapio, itensNaTabela);
        if (item == null) {
            return;
        }
        if (item.isItemDisponivel()) {
            item.itemNaoEstaDisponivel();
        } else {
            item.itemEstaDisponivel();
        }
        atualizar();
    }

    private void alternarPratoDoDia() {
        ItemCardapio item = selecionado(tabelaCardapio, itensNaTabela);
        if (item == null) {
            return;
        }
        if (item.isEhPratoDoDia()) {
            item.itemNaoEhPratoDoDia();
        } else {
            item.itemEhPratoDoDia();
        }
        atualizar();
    }

    // Aba cupons

    private JPanel criarAbaCupons() {
        JButton botaoNovo = new JButton("Novo cupom");
        botaoNovo.addActionListener(e -> novoCupom());
        return abaComTabela(tabelaCupons, botaoNovo);
    }

    private void atualizarCupons() {
        modeloCupons.setRowCount(0);
        for (Cupom cupom : restaurante.getCupons()) {
            modeloCupons.addRow(new Object[] { cupom.getCodigo(), cupom.descricao(),
                    cupom.getValidade().format(FORMATO_DATA) });
        }
    }

    private void novoCupom() {
        JTextField codigo = new JTextField();
        JComboBox<String> tipo = new JComboBox<>(new String[] { "Percentual (%)", "Valor fixo (R$)" });
        JTextField valor = new JTextField();
        JTextField validade = new JTextField(LocalDate.now().plusDays(30).format(FORMATO_DATA));
        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("Codigo (ex.: DEZOFF)"));
        form.add(codigo);
        form.add(new JLabel("Tipo de desconto"));
        form.add(tipo);
        form.add(new JLabel("Valor do desconto"));
        form.add(valor);
        form.add(new JLabel("Valido ate (dd/mm/aaaa)"));
        form.add(validade);
        int resposta = JOptionPane.showConfirmDialog(this, form, "Novo cupom", JOptionPane.OK_CANCEL_OPTION);
        if (resposta != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            double numero = Double.parseDouble(valor.getText().trim().replace(',', '.'));
            LocalDate data = LocalDate.parse(validade.getText().trim(), FORMATO_DATA);
            Cupom cupom;
            if (tipo.getSelectedIndex() == 0) {
                cupom = new CupomPercentual(codigo.getText().trim().toUpperCase(), restaurante.getId(), data, numero);
            } else {
                cupom = new CupomValorFixo(codigo.getText().trim().toUpperCase(), restaurante.getId(), data, numero);
            }
            restaurante.adicionarCupom(cupom); // valida e não deixa repetir o código
            atualizar();
        } catch (NumberFormatException e) {
            aviso("O valor do desconto deve ser um numero.");
        } catch (DateTimeParseException e) {
            aviso("Data invalida. Use o formato dd/mm/aaaa.");
        } catch (ValidacaoException e) {
            aviso(e.getMessage());
        }
    }

    // Aba funcionamento

    private JPanel criarAbaFuncionamento() {
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Situacao"));
        form.add(aberto);
        form.add(new JLabel("Tipo de comida"));
        form.add(campoTipoComida);
        form.add(new JLabel("Horario de funcionamento"));
        form.add(campoHorario);
        form.add(new JLabel("Limite de pedidos em andamento"));
        form.add(campoLimite);
        form.add(new JLabel("Ocupacao agora"));
        form.add(ocupacao);

        JButton botaoSalvar = new JButton("Salvar");
        botaoSalvar.addActionListener(e -> salvarFuncionamento());
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(botaoSalvar);

        JPanel aba = new JPanel(new BorderLayout(10, 10));
        aba.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 300));
        aba.add(form, BorderLayout.NORTH);
        aba.add(botoes, BorderLayout.CENTER);
        return aba;
    }

    private void atualizarFuncionamento() {
        aberto.setSelected(restaurante.isRestauranteAberto());
        campoTipoComida.setText(restaurante.getTipoComida());
        campoHorario.setText(restaurante.getHorarioDeFuncionamento());
        campoLimite.setText(String.valueOf(restaurante.getLimitePedidos()));
        ocupacao.setText(sistema.contarPedidosEmAndamento(restaurante) + " de " + restaurante.getLimitePedidos()
                + " pedidos em andamento");
    }

    private void salvarFuncionamento() {
        try {
            restaurante.setTipoComida(campoTipoComida.getText().trim());
            restaurante.setHorarioDeFuncionamento(campoHorario.getText().trim());
            restaurante.setLimitePedidos(Integer.parseInt(campoLimite.getText().trim()));
            if (aberto.isSelected()) {
                restaurante.abrirRestaurante();
            } else {
                restaurante.fecharRestaurante();
            }
            mensagem("Configuracoes salvas.");
            atualizar();
        } catch (NumberFormatException e) {
            aviso("O limite de pedidos deve ser um numero inteiro.");
        } catch (ValidacaoException e) {
            aviso(e.getMessage());
        }
    }

    // Métodos da classe mãe

    @Override
    public void atualizar() {
        atualizarParteComum();
        atualizarPedidos();
        atualizarCardapio();
        atualizarCupons();
        atualizarFuncionamento();
    }

    @Override
    protected String textoDoTopo() {
        String situacao = restaurante.isRestauranteAberto() ? "Aberto" : "Fechado";
        return "  |  " + situacao + "  |  Avaliacao: " + nota(restaurante.calcularMediaDasNotas());
    }
}