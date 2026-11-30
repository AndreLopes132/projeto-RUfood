// Abel Gomes da Silva - 202535040
// André Silva Lopes - 202576022
// Artur Barcelos Damasceno - 202576038
// Lucas Grassano Dias Gonçalves - 202535026

package br.ufjf.rufood.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

import br.ufjf.rufood.exceptions.SaldoInsuficienteException;
import br.ufjf.rufood.exceptions.ValidacaoException;
import br.ufjf.rufood.model.Avaliacao;
import br.ufjf.rufood.model.Cliente;
import br.ufjf.rufood.model.ItemCardapio;
import br.ufjf.rufood.model.Pedido;
import br.ufjf.rufood.model.Restaurante;
import br.ufjf.rufood.model.Usuario;

// Tela do Cliente: busca restaurante, monta e paga o pedido, acompanha os pedidos,
// da gorjeta, avalia e adiciona credito.
public class TelaCliente extends TelaUsuario {

    private final Cliente cliente;

    // aba "Restaurantes"
    private final JTextField campoBusca = new JTextField(20);
    private final DefaultTableModel modeloRestaurantes =
            criarModelo("Restaurante", "Tipo de comida", "Horario", "Situacao", "Avaliacao");
    private final JTable tabelaRestaurantes = criarTabela(modeloRestaurantes);
    private List<Restaurante> restaurantesNaTabela = new ArrayList<>();

    // aba "Fazer pedido"
    private Pedido pedidoAtual; // pedido sendo montado (ainda não pago)
    private final JLabel tituloPedido = new JLabel("Escolha um restaurante na aba Restaurantes.");
    private final DefaultTableModel modeloCardapio =
            criarModelo("Secao", "Item", "Descricao", "Preco", "Destaque");
    private final JTable tabelaCardapio = criarTabela(modeloCardapio);
    private List<ItemCardapio> itensNaTabela = new ArrayList<>();
    private final JSpinner quantidade = new JSpinner(new SpinnerNumberModel(1, 1, 50, 1));
    private final JTextField campoCupom = new JTextField(10);
    private final JTextArea resumo = new JTextArea();

    // aba "Meus pedidos"
    private final DefaultTableModel modeloPedidos =
            criarModelo("Pedido", "Restaurante", "Situacao", "Total", "Codigo de entrega", "Motoboy");
    private final JTable tabelaPedidos = criarTabela(modeloPedidos);
    private List<Pedido> pedidosNaTabela = new ArrayList<>();

    // aba "Carteira"
    private final JLabel saldo = new JLabel();

    public TelaCliente(JanelaPrincipal janela, Cliente cliente) {
        super(janela, cliente);
        this.cliente = cliente;

        abas.addTab("Restaurantes", criarAbaRestaurantes());
        abas.addTab("Fazer pedido", criarAbaPedido());
        abas.addTab("Meus pedidos", criarAbaMeusPedidos());
        abas.addTab("Carteira", criarAbaCarteira());
        adicionarAbaMeusDados();
    }

    // Aba restaurantes

    private JPanel criarAbaRestaurantes() {
        JButton botaoBuscar = new JButton("Buscar");
        JButton botaoAbrir = new JButton("Ver cardapio e fazer pedido");
        botaoBuscar.addActionListener(e -> atualizarRestaurantes());
        campoBusca.addActionListener(e -> atualizarRestaurantes());
        botaoAbrir.addActionListener(e -> comecarPedido());

        JPanel busca = new JPanel(new FlowLayout(FlowLayout.LEFT));
        busca.add(new JLabel("Buscar por nome ou tipo de comida:"));
        busca.add(campoBusca);
        busca.add(botaoBuscar);

        JPanel aba = abaComTabela(tabelaRestaurantes, botaoAbrir);
        aba.add(busca, BorderLayout.NORTH);
        return aba;
    }

    private void atualizarRestaurantes() {
        restaurantesNaTabela = sistema.buscarRestaurantes(campoBusca.getText());
        modeloRestaurantes.setRowCount(0);
        for (Restaurante r : restaurantesNaTabela) {
            String situacao;
            if (!r.isRestauranteAberto()) {
                situacao = "Fechado";
            } else if (!sistema.podeReceberPedidos(r)) {
                situacao = "Limite de pedidos atingido";
            } else {
                situacao = "Aberto";
            }
            modeloRestaurantes.addRow(new Object[] { r.getNome(), r.getTipoComida(),
                    r.getHorarioDeFuncionamento(), situacao, nota(r.calcularMediaDasNotas()) });
        }
    }

    // Cria um pedido novo no restaurante escolhido e vai para a aba "Fazer pedido".
    private void comecarPedido() {
        Restaurante restaurante = selecionado(tabelaRestaurantes, restaurantesNaTabela);
        if (restaurante == null) {
            return;
        }
        try {
            pedidoAtual = sistema.criarPedido(cliente, restaurante); // barra restaurante fechado/lotado
            campoCupom.setText("");
            abas.setSelectedIndex(1);
            atualizar();
        } catch (ValidacaoException e) {
            aviso(e.getMessage());
        }
    }

    // Aba fazer pedido

    private JPanel criarAbaPedido() {
        tituloPedido.setFont(tituloPedido.getFont().deriveFont(Font.BOLD, 14f));
        resumo.setEditable(false);
        resumo.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));

        JButton botaoAdicionar = new JButton("Adicionar ao pedido");
        JButton botaoCupom = new JButton("Aplicar cupom");
        JButton botaoConfirmar = new JButton("Confirmar e pagar");
        JButton botaoCancelar = new JButton("Cancelar pedido");
        botaoAdicionar.addActionListener(e -> adicionarItem());
        botaoCupom.addActionListener(e -> aplicarCupom());
        botaoConfirmar.addActionListener(e -> confirmarPedido());
        botaoCancelar.addActionListener(e -> cancelarPedido());

        JPanel esquerda = new JPanel(new BorderLayout(6, 6));
        esquerda.add(new JLabel("Cardapio: pratos do dia em destaque no topo, depois os itens de cada secao"), BorderLayout.NORTH);
        esquerda.add(new JScrollPane(tabelaCardapio), BorderLayout.CENTER);
        JPanel adicionar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        adicionar.add(new JLabel("Quantidade:"));
        adicionar.add(quantidade);
        adicionar.add(botaoAdicionar);
        esquerda.add(adicionar, BorderLayout.SOUTH);

        JPanel direita = new JPanel(new BorderLayout(6, 6));
        direita.add(new JLabel("Resumo do pedido"), BorderLayout.NORTH);
        direita.add(new JScrollPane(resumo), BorderLayout.CENTER);
        JPanel acoes = new JPanel(new GridLayout(0, 1, 4, 4));
        JPanel cupom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        cupom.add(new JLabel("Cupom:"));
        cupom.add(campoCupom);
        cupom.add(botaoCupom);
        acoes.add(cupom);
        JPanel finais = new JPanel(new FlowLayout(FlowLayout.LEFT));
        finais.add(botaoConfirmar);
        finais.add(botaoCancelar);
        acoes.add(finais);
        direita.add(acoes, BorderLayout.SOUTH);

        JSplitPane divisao = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, esquerda, direita);
        divisao.setResizeWeight(0.6);

        JPanel aba = new JPanel(new BorderLayout(8, 8));
        aba.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        aba.add(tituloPedido, BorderLayout.NORTH);
        aba.add(divisao, BorderLayout.CENTER);
        return aba;
    }

    private void atualizarPedidoAtual() {
        modeloCardapio.setRowCount(0);
        itensNaTabela = new ArrayList<>();
        if (pedidoAtual == null) {
            tituloPedido.setText("Escolha um restaurante na aba Restaurantes.");
            resumo.setText("");
            return;
        }
        Restaurante restaurante = pedidoAtual.getRestaurante();
        tituloPedido.setText("Pedido em " + restaurante.getNome() + "  (seu saldo: " + dinheiro(cliente.getSaldo()) + ")");

        // pratos do dia primeiro (seção de destaque)
        List<ItemCardapio> outros = new ArrayList<>();
        for (ItemCardapio item : restaurante.getItensDisponiveis()) {
            if (item.isEhPratoDoDia()) {
                itensNaTabela.add(item);
            } else {
                outros.add(item);
            }
        }
        // depois os outros itens, agrupados por seção (todos os "Pratos" juntos, todas as "Bebidas" juntas...)
        // o Comparator diz pra lista ser ordenada pelo nome da seção, sem ligar pra maiúsculas e minúsculas
        outros.sort(Comparator.comparing(ItemCardapio::getSecao, String.CASE_INSENSITIVE_ORDER));
        itensNaTabela.addAll(outros);
        for (ItemCardapio item : itensNaTabela) {
            modeloCardapio.addRow(new Object[] { item.getSecao(), item.getNome(), item.getDescricao(),
                    dinheiro(item.getPreco()), item.isEhPratoDoDia() ? "Prato do dia" : "" });
        }
        resumo.setText(pedidoAtual.gerarResumo());
    }

    private void adicionarItem() {
        if (pedidoAtual == null) {
            aviso("Escolha um restaurante primeiro.");
            return;
        }
        ItemCardapio item = selecionado(tabelaCardapio, itensNaTabela);
        if (item == null) {
            return;
        }
        try {
            pedidoAtual.adicionarItem(item, (Integer) quantidade.getValue());
            quantidade.setValue(1);
            atualizarPedidoAtual();
        } catch (ValidacaoException e) {
            aviso(e.getMessage());
        }
    }

    private void aplicarCupom() {
        if (pedidoAtual == null) {
            aviso("Escolha um restaurante primeiro.");
            return;
        }
        try {
            // busca o cupom no restaurante e aplica: o desconto depende do tipo do cupom (polimorfismo)
            pedidoAtual.aplicarCupom(pedidoAtual.getRestaurante().buscarCupom(campoCupom.getText().trim()));
            atualizarPedidoAtual();
        } catch (ValidacaoException e) {
            aviso(e.getMessage());
        }
    }

    private void confirmarPedido() {
        if (pedidoAtual == null) {
            aviso("Escolha um restaurante primeiro.");
            return;
        }
        int resposta = JOptionPane.showConfirmDialog(this, pedidoAtual.gerarResumo() + "\n\nConfirmar e pagar?",
                "Confirmar pedido", JOptionPane.YES_NO_OPTION);
        if (resposta != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            sistema.confirmarPedido(pedidoAtual);
            mensagem("Pedido " + pedidoAtual.getID() + " confirmado! Codigo de entrega: "
                    + pedidoAtual.getCodigoEntrega() + "\nInforme esse codigo ao motoboy na entrega.");
            pedidoAtual = null;
            abas.setSelectedIndex(2); // vai para "Meus pedidos"
            atualizar();
        } catch (SaldoInsuficienteException e) {
            aviso(e.getMessage() + "\nAdicione credito na aba Carteira.");
        } catch (ValidacaoException e) {
            aviso(e.getMessage());
        }
    }

    private void cancelarPedido() {
        pedidoAtual = null; // o pedido ainda não foi pago, então é só descartar
        atualizar();
    }

    // Aba meus pedidos

    private JPanel criarAbaMeusPedidos() {
        JButton botaoResumo = new JButton("Ver resumo");
        JButton botaoGorjeta = new JButton("Dar gorjeta");
        JButton botaoAvaliar = new JButton("Avaliar restaurante e motoboy");
        botaoResumo.addActionListener(e -> verResumo());
        botaoGorjeta.addActionListener(e -> darGorjeta());
        botaoAvaliar.addActionListener(e -> avaliar());
        return abaComTabela(tabelaPedidos, botaoResumo, botaoGorjeta, botaoAvaliar);
    }

    private void atualizarMeusPedidos() {
        pedidosNaTabela = sistema.getPedidosDoUsuario(cliente); // os que aguardam ação vêm primeiro
        modeloPedidos.setRowCount(0);
        for (Pedido p : pedidosNaTabela) {
            modeloPedidos.addRow(new Object[] { p.getID(), p.getRestaurante().getNome(), p.getSituacao(),
                    dinheiro(p.getValorTotal()), p.getCodigoEntrega(),
                    p.getMotoboy() == null ? "-" : p.getMotoboy().getNomeComNota() }); // nome com a média, ex.: "Ze (4.5)"
        }
    }

    private void verResumo() {
        Pedido pedido = selecionado(tabelaPedidos, pedidosNaTabela);
        if (pedido != null) {
            mensagem(pedido.gerarResumo() + "\n\nSituacao: " + pedido.getSituacao());
        }
    }

    private void darGorjeta() {
        Pedido pedido = selecionado(tabelaPedidos, pedidosNaTabela);
        if (pedido == null) {
            return;
        }
        Double valor = pedirValor("Valor da gorjeta para o motoboy (R$):");
        if (valor == null) {
            return;
        }
        try {
            pedido.darGorjeta(valor); // só depois de entregue; sai do saldo
            mensagem("Gorjeta enviada. Saldo atual: " + dinheiro(cliente.getSaldo()));
            atualizar();
        } catch (SaldoInsuficienteException e) {
            aviso(e.getMessage());
        } catch (ValidacaoException e) {
            aviso(e.getMessage());
        }
    }

    private void avaliar() {
        Pedido pedido = selecionado(tabelaPedidos, pedidosNaTabela);
        if (pedido == null) {
            return;
        }
        if (!pedido.isEntregue()) {
            aviso("So e possivel avaliar depois que o pedido for entregue.");
            return;
        }
        JComboBox<Integer> notaRestaurante = new JComboBox<>(new Integer[] { 5, 4, 3, 2, 1 });
        JComboBox<Integer> notaMotoboy = new JComboBox<>(new Integer[] { 5, 4, 3, 2, 1 });
        JTextField comentario = new JTextField();
        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("Nota do restaurante (1 a 5)"));
        form.add(notaRestaurante);
        form.add(new JLabel("Nota do motoboy (1 a 5)"));
        form.add(notaMotoboy);
        form.add(new JLabel("Comentario"));
        form.add(comentario);
        int resposta = JOptionPane.showConfirmDialog(this, form, "Avaliar pedido " + pedido.getID(),
                JOptionPane.OK_CANCEL_OPTION);
        if (resposta != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            pedido.getRestaurante().adicionarAvaliacao(pedido, new Avaliacao("A-" + pedido.getID() + "-R", pedido.getID(),
                    cliente.getId(), cliente.getId(), Usuario.TIPO_RESTAURANTE,
                    (Integer) notaRestaurante.getSelectedItem(), comentario.getText()));
            pedido.getMotoboy().adicionarAvaliacao(pedido, new Avaliacao("A-" + pedido.getID() + "-M", pedido.getID(),
                    cliente.getId(), cliente.getId(), Usuario.TIPO_MOTOBOY,
                    (Integer) notaMotoboy.getSelectedItem(), comentario.getText()));
            mensagem("Obrigado pela avaliacao!");
            atualizar();
        } catch (ValidacaoException e) {
            aviso(e.getMessage()); // ex.: pedido já avaliado
        }
    }

    // Aba carteira

    private JPanel criarAbaCarteira() {
        saldo.setFont(saldo.getFont().deriveFont(Font.BOLD, 22f));
        JButton botaoCredito = new JButton("Adicionar credito");
        botaoCredito.addActionListener(e -> adicionarCredito());
        JPanel aba = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 16));
        aba.add(saldo);
        aba.add(botaoCredito);
        return aba;
    }

    // A recarga é simulada, como pede o enunciado (sem meio de pagamento real).
    private void adicionarCredito() {
        Double valor = pedirValor("Quanto deseja adicionar ao saldo (R$)?");
        if (valor == null) {
            return;
        }
        try {
            cliente.adicionarCredito(valor);
            atualizar();
        } catch (ValidacaoException e) {
            aviso(e.getMessage());
        }
    }

    // Métodos da classe mãe

    @Override
    public void atualizar() {
        atualizarParteComum();
        atualizarRestaurantes();
        atualizarPedidoAtual();
        atualizarMeusPedidos();
        saldo.setText("Saldo: " + dinheiro(cliente.getSaldo()));
    }

    @Override
    protected String textoDoTopo() {
        return "  |  Saldo: " + dinheiro(cliente.getSaldo());
    }
}