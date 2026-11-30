// Abel Gomes da Silva - 202535040
// André Silva Lopes - 202576022
// Artur Barcelos Damasceno - 202576038
// Lucas Grassano Dias Gonçalves - 202535026

package br.ufjf.rufood.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import br.ufjf.rufood.exceptions.ValidacaoException;
import br.ufjf.rufood.model.Endereco;
import br.ufjf.rufood.model.Pedido;
import br.ufjf.rufood.model.Usuario;
import br.ufjf.rufood.service.RUfoodSistema;

// Classe abstrata com o que as telas de Cliente, Restaurante e Motoboy tem em comum:
// o topo com o nome e o botao Sair, as abas, a aba "Meus dados" e alguns metodos de ajuda
// pra montar tabelas e mostrar mensagens.
// Cada tela filha e obrigada a implementar atualizar() e textoDoTopo().
public abstract class TelaUsuario extends JPanel {

    protected final JanelaPrincipal janela;
    protected final RUfoodSistema sistema;
    protected final JTabbedPane abas = new JTabbedPane();
    private final Usuario usuario;
    private final JLabel topo = new JLabel();

    // campos da aba "Meus dados"
    private final JTextField campoNome = new JTextField();
    private final JTextField campoEmail = new JTextField();
    private final JPasswordField campoSenha = new JPasswordField();
    private final JTextField campoLogradouro = new JTextField();
    private final JTextField campoX = new JTextField();
    private final JTextField campoY = new JTextField();

    protected TelaUsuario(JanelaPrincipal janela, Usuario usuario) {
        this.janela = janela;
        this.sistema = janela.getSistema();
        this.usuario = usuario;

        setLayout(new BorderLayout());
        topo.setFont(topo.getFont().deriveFont(Font.BOLD, 16f));
        JButton botaoAtualizar = new JButton("Atualizar");
        JButton botaoSair = new JButton("Sair");
        botaoAtualizar.addActionListener(e -> atualizar());
        botaoSair.addActionListener(e -> janela.sair());

        JPanel barra = new JPanel(new BorderLayout());
        barra.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        barra.add(topo, BorderLayout.WEST);
        JPanel botoesTopo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        botoesTopo.add(botaoAtualizar);
        botoesTopo.add(botaoSair);
        barra.add(botoesTopo, BorderLayout.EAST);

        add(barra, BorderLayout.NORTH);
        add(abas, BorderLayout.CENTER);
        // sempre que troca de aba, os dados são recarregados
        abas.addChangeListener(e -> atualizar());
    }

    // Métodos que as filhas implementam

    // Recarrega as tabelas e textos da tela com os dados atuais do sistema.
    public abstract void atualizar();

    // Informação extra no topo (ex.: saldo do cliente, se o restaurante está aberto).
    protected abstract String textoDoTopo();

    // Partes comuns

    // Cada filha chama no fim do seu construtor, depois de criar as suas abas.
    protected void adicionarAbaMeusDados() {
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Nome"));
        form.add(campoNome);
        form.add(new JLabel("E-mail"));
        form.add(campoEmail);
        form.add(new JLabel("Senha"));
        form.add(campoSenha);
        form.add(new JLabel("Endereco (logradouro)"));
        form.add(campoLogradouro);
        form.add(new JLabel("Coordenada X (km)"));
        form.add(campoX);
        form.add(new JLabel("Coordenada Y (km)"));
        form.add(campoY);

        JButton botaoSalvar = new JButton("Salvar alteracoes");
        JButton botaoExcluir = new JButton("Excluir minha conta");
        botaoSalvar.addActionListener(e -> salvarMeusDados());
        botaoExcluir.addActionListener(e -> excluirConta());
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(botaoSalvar);
        botoes.add(botaoExcluir);

        JPanel aba = new JPanel(new BorderLayout(10, 10));
        aba.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 300));
        aba.add(form, BorderLayout.NORTH);
        aba.add(botoes, BorderLayout.CENTER);
        abas.addTab("Meus dados", aba);
    }

    // Atualiza o topo e os campos da aba "Meus dados". As filhas chamam dentro do atualizar().
    protected void atualizarParteComum() {
        topo.setText(usuario.getNome() + " (" + usuario.tipoDeUsuario() + ")" + textoDoTopo());
        campoNome.setText(usuario.getNome());
        campoEmail.setText(usuario.getEmail());
        campoSenha.setText(usuario.getSenha());
        Endereco endereco = usuario.getEndereco();
        campoLogradouro.setText(endereco.getLogradouro());
        campoX.setText(String.valueOf(endereco.getX()));
        campoY.setText(String.valueOf(endereco.getY()));

        // Toda acao das telas (aceitar, pagar, entregar, avaliar...) termina chamando atualizar(),
        // e o atualizar() de cada tela passa por aqui. Entao salvar aqui garante que o arquivo
        // fica sempre em dia, mesmo se o programa for fechado pelo botao Stop do IntelliJ.
        janela.salvarDados();
    }

    private void salvarMeusDados() {
        try {
            Endereco endereco = new Endereco(campoLogradouro.getText().trim(),
                    Integer.parseInt(campoX.getText().trim()), Integer.parseInt(campoY.getText().trim()));
            sistema.editarUsuario(usuario, campoNome.getText(), campoEmail.getText(),
                    new String(campoSenha.getPassword()), endereco);
            mensagem("Dados atualizados.");
            atualizar();
        } catch (NumberFormatException e) {
            aviso("As coordenadas X e Y devem ser numeros inteiros.");
        } catch (ValidacaoException e) {
            aviso(e.getMessage());
        }
    }

    private void excluirConta() {
        int resposta = JOptionPane.showConfirmDialog(this, "Excluir sua conta? Isso nao pode ser desfeito.",
                "Excluir conta", JOptionPane.YES_NO_OPTION);
        if (resposta != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            sistema.removerUsuario(usuario.getId());
            mensagem("Conta excluida.");
            janela.sair();
        } catch (ValidacaoException e) {
            aviso(e.getMessage());
        }
    }

    // Regra do enunciado: ao entrar, o usuário vê primeiro os pedidos que aguardam uma ação sua.
    public void mostrarPedidosAguardandoAcao() {
        List<Pedido> pendentes = sistema.getPedidosAguardandoAcao(usuario);
        if (pendentes.isEmpty()) {
            return;
        }
        String texto = "Pedidos aguardando uma acao sua:\n";
        for (Pedido pedido : pendentes) {
            texto += "- " + pedido + "\n";
        }
        JOptionPane.showMessageDialog(this, texto, "Atencao", JOptionPane.INFORMATION_MESSAGE);
    }

    // Ajudantes para as filhas

    // Cria o "modelo" de uma tabela com as colunas informadas (as células não são editáveis).
    protected DefaultTableModel criarModelo(String... colunas) {
        return new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
    }

    // Cria uma tabela em que só dá para selecionar uma linha por vez.
    protected JTable criarTabela(DefaultTableModel modelo) {
        JTable tabela = new JTable(modelo);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setRowHeight(24);
        tabela.getTableHeader().setReorderingAllowed(false);
        return tabela;
    }

    // Monta uma aba com uma tabela no meio e botões embaixo.
    protected JPanel abaComTabela(JTable tabela, JButton... botoes) {
        JPanel aba = new JPanel(new BorderLayout(8, 8));
        aba.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        aba.add(new JScrollPane(tabela), BorderLayout.CENTER);
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT));
        for (JButton botao : botoes) {
            barra.add(botao);
        }
        aba.add(barra, BorderLayout.SOUTH);
        return aba;
    }

    // Devolve o item da lista que corresponde à linha selecionada na tabela (ou null).
    protected <T> T selecionado(JTable tabela, List<T> lista) {
        int linha = tabela.getSelectedRow();
        if (linha < 0 || linha >= lista.size()) {
            aviso("Selecione uma linha da tabela primeiro.");
            return null;
        }
        return lista.get(linha);
    }

    // Pede um valor em reais ao usuário. Devolve null se ele cancelar ou digitar algo inválido.
    protected Double pedirValor(String pergunta) {
        String texto = JOptionPane.showInputDialog(this, pergunta);
        if (texto == null || texto.trim().isEmpty()) {
            return null;
        }
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            aviso("Digite um numero valido (ex.: 10 ou 10.50).");
            return null;
        }
    }

    protected static String dinheiro(double valor) {
        return String.format("R$ %.2f", valor);
    }

    // Média das avaliações formatada (ou "sem avaliacoes" quando ainda não tem nenhuma).
    protected static String nota(double media) {
        return media == 0.0 ? "sem avaliacoes" : String.format("%.1f de 5", media);
    }

    protected void mensagem(String texto) {
        JOptionPane.showMessageDialog(this, texto);
    }

    protected void aviso(String texto) {
        JOptionPane.showMessageDialog(this, texto, "Atencao", JOptionPane.WARNING_MESSAGE);
    }
}