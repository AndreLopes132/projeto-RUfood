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
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import br.ufjf.rufood.exceptions.ValidacaoException;
import br.ufjf.rufood.model.Motoboy;
import br.ufjf.rufood.model.Pedido;

// Tela do Motoboy: escolhe os pedidos disponiveis, faz as entregas (com o codigo do cliente),
// muda a disponibilidade e as preferencias e consulta o extrato.
public class TelaMotoboy extends TelaUsuario {

    private final Motoboy motoboy;

    // aba "Minhas entregas"
    private final DefaultTableModel modeloMinhas =
            criarModelo("Pedido", "Retirada", "Entrega", "Distancia", "Frete", "Situacao");
    private final JTable tabelaMinhas = criarTabela(modeloMinhas);
    private List<Pedido> minhasNaTabela = new ArrayList<>();

    // aba "Pedidos disponiveis"
    private final DefaultTableModel modeloDisponiveis =
            criarModelo("Pedido", "Restaurante", "Retirada", "Entrega", "Distancia", "Frete", "Volume");
    private final JTable tabelaDisponiveis = criarTabela(modeloDisponiveis);
    private List<Pedido> disponiveisNaTabela = new ArrayList<>();
    private final JLabel avisoDisponibilidade = new JLabel();

    // aba "Preferencias"
    private final JCheckBox disponivel = new JCheckBox("Disponivel para entregas");
    private final JTextField campoFreteMinimo = new JTextField();
    private final JTextField campoVolumeMaximo = new JTextField();

    // aba "Extrato"
    private final JTextArea extrato = new JTextArea();

    public TelaMotoboy(JanelaPrincipal janela, Motoboy motoboy) {
        super(janela, motoboy);
        this.motoboy = motoboy;

        abas.addTab("Minhas entregas", criarAbaMinhasEntregas());
        abas.addTab("Pedidos disponiveis", criarAbaDisponiveis());
        abas.addTab("Preferencias", criarAbaPreferencias());
        abas.addTab("Extrato", criarAbaExtrato());
        adicionarAbaMeusDados();
    }

    // Aba minhas entregas

    private JPanel criarAbaMinhasEntregas() {
        JButton botaoSair = new JButton("Sair para entrega");
        JButton botaoEncerrar = new JButton("Encerrar entrega (codigo do cliente)");
        botaoSair.addActionListener(e -> sairParaEntrega());
        botaoEncerrar.addActionListener(e -> encerrarEntrega());
        JPanel aba = abaComTabela(tabelaMinhas, botaoSair, botaoEncerrar);
        aba.add(new JLabel("Entregas que aguardam uma acao sua aparecem primeiro."), BorderLayout.NORTH);
        return aba;
    }

    private void atualizarMinhasEntregas() {
        minhasNaTabela = sistema.getPedidosDoUsuario(motoboy);
        modeloMinhas.setRowCount(0);
        for (Pedido p : minhasNaTabela) {
            modeloMinhas.addRow(new Object[] { p.getID(), p.getEnderecoRetirada(), p.getEnderecoEntrega(),
                    p.getDistanciaKm() + " km", dinheiro(p.getFrete()), p.getSituacao() });
        }
    }

    private void sairParaEntrega() {
        Pedido pedido = selecionado(tabelaMinhas, minhasNaTabela);
        if (pedido == null) {
            return;
        }
        try {
            motoboy.iniciarEntrega(pedido); // confere se o pedido é deste motoboy e se já pode sair
            atualizar();
        } catch (ValidacaoException e) {
            aviso(e.getMessage());
        }
    }

    private void encerrarEntrega() {
        Pedido pedido = selecionado(tabelaMinhas, minhasNaTabela);
        if (pedido == null) {
            return;
        }
        String codigo = JOptionPane.showInputDialog(this, "Codigo de entrega informado pelo cliente:");
        if (codigo == null) {
            return;
        }
        try {
            motoboy.encerrarEntrega(pedido, codigo.trim()); // código errado: a entrega não é encerrada
            mensagem("Entrega concluida! Frete de " + dinheiro(pedido.getFrete()) + " adicionado ao extrato.");
            atualizar();
        } catch (ValidacaoException e) {
            aviso(e.getMessage());
        }
    }

    // Aba pedidos disponíveis

    private JPanel criarAbaDisponiveis() {
        JButton botaoAssumir = new JButton("Assumir entrega");
        botaoAssumir.addActionListener(e -> assumir());
        JPanel aba = abaComTabela(tabelaDisponiveis, botaoAssumir);
        aba.add(avisoDisponibilidade, BorderLayout.NORTH);
        return aba;
    }

    private void atualizarDisponiveis() {
        // pedidos aceitos pelo restaurante, sem entregador e compatíveis com as preferências
        disponiveisNaTabela = sistema.getPedidosDisponiveisParaEntrega(motoboy);
        modeloDisponiveis.setRowCount(0);
        for (Pedido p : disponiveisNaTabela) {
            modeloDisponiveis.addRow(new Object[] { p.getID(), p.getRestaurante().getNome(),
                    p.getEnderecoRetirada(), p.getEnderecoEntrega(), p.getDistanciaKm() + " km",
                    dinheiro(p.getFrete()), p.getVolume() + " itens" });
        }
        if (motoboy.isDisponivelPraEntrega()) {
            avisoDisponibilidade.setText("Pedidos compativeis com frete minimo de " + dinheiro(motoboy.getFreteMinimo())
                    + " e volume maximo de " + motoboy.getVolumeMaximoDaBag() + " itens.");
        } else {
            avisoDisponibilidade.setText("Voce esta indisponivel. Mude na aba Preferencias para ver os pedidos.");
        }
    }

    private void assumir() {
        Pedido pedido = selecionado(tabelaDisponiveis, disponiveisNaTabela);
        if (pedido == null) {
            return;
        }
        try {
            sistema.assumirEntrega(motoboy, pedido); // um pedido só pode ser assumido por um motoboy
            mensagem("Entrega do pedido " + pedido.getID() + " assumida. Retire em: " + pedido.getEnderecoRetirada());
            abas.setSelectedIndex(0);
            atualizar();
        } catch (ValidacaoException e) {
            aviso(e.getMessage());
        }
    }

    // Aba preferências

    private JPanel criarAbaPreferencias() {
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Disponibilidade"));
        form.add(disponivel);
        form.add(new JLabel("Frete minimo aceito (R$)"));
        form.add(campoFreteMinimo);
        form.add(new JLabel("Volume maximo da entrega (itens)"));
        form.add(campoVolumeMaximo);
        JButton botaoSalvar = new JButton("Salvar");
        botaoSalvar.addActionListener(e -> salvarPreferencias());
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(botaoSalvar);

        JPanel aba = new JPanel(new BorderLayout(10, 10));
        aba.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 300));
        aba.add(form, BorderLayout.NORTH);
        aba.add(botoes, BorderLayout.CENTER);
        return aba;
    }

    private void atualizarPreferencias() {
        disponivel.setSelected(motoboy.isDisponivelPraEntrega());
        campoFreteMinimo.setText(String.valueOf(motoboy.getFreteMinimo()));
        campoVolumeMaximo.setText(String.valueOf(motoboy.getVolumeMaximoDaBag()));
    }

    private void salvarPreferencias() {
        try {
            motoboy.setFreteMinimo(Double.parseDouble(campoFreteMinimo.getText().trim().replace(',', '.')));
            motoboy.setVolumeMaximoDaBag(Integer.parseInt(campoVolumeMaximo.getText().trim()));
            if (disponivel.isSelected()) {
                motoboy.ficarDisponivel();
            } else {
                motoboy.ficarIndisponivel();
            }
            mensagem("Preferencias salvas.");
            atualizar();
        } catch (NumberFormatException e) {
            aviso("Frete minimo deve ser um numero e volume maximo um numero inteiro.");
        } catch (ValidacaoException e) {
            aviso(e.getMessage());
        }
    }

    // Aba extrato

    private JPanel criarAbaExtrato() {
        extrato.setEditable(false);
        extrato.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JPanel aba = new JPanel(new BorderLayout());
        aba.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        aba.add(new JScrollPane(extrato), BorderLayout.CENTER);
        return aba;
    }

    // Métodos da classe mãe

    @Override
    public void atualizar() {
        atualizarParteComum();
        atualizarMinhasEntregas();
        atualizarDisponiveis();
        atualizarPreferencias();
        extrato.setText(motoboy.gerarExtrato());
    }

    @Override
    protected String textoDoTopo() {
        String situacao = motoboy.isDisponivelPraEntrega() ? "Disponivel" : "Indisponivel";
        return "  |  " + situacao + "  |  Avaliacao: " + nota(motoboy.calcularMediaDasNotas());
    }
}