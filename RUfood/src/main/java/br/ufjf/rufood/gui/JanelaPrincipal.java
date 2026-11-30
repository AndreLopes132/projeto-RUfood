// Abel Gomes da Silva - 202535040
// André Silva Lopes - 202576022
// Artur Barcelos Damasceno - 202576038
// Lucas Grassano Dias Gonçalves - 202535026

package br.ufjf.rufood.gui;

import java.awt.CardLayout;
import java.awt.Dimension;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import br.ufjf.rufood.model.Usuario;
import br.ufjf.rufood.service.RUfoodSistema;

// Janela principal do programa. Usa um CardLayout, que funciona como um baralho:
// todas as telas ficam empilhadas e a gente escolhe qual aparece (login, cadastro...).
public class JanelaPrincipal extends JFrame {

    private static final String LOGIN = "login";
    private static final String CADASTRO = "cadastro";

    private final RUfoodSistema sistema;
    private final CardLayout cartoes = new CardLayout();
    private final JPanel conteudo = new JPanel(cartoes);
    private final TelaLogin telaLogin;

    public JanelaPrincipal(RUfoodSistema sistema) {
        super("RUFood");
        this.sistema = sistema;

        telaLogin = new TelaLogin(this);
        conteudo.add(telaLogin, LOGIN);
        conteudo.add(new TelaCadastro(this), CADASTRO);
        setContentPane(conteudo);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 600));
        setSize(1050, 680);
        setLocationRelativeTo(null); // abre no meio da tela
        mostrarLogin();
    }

    public RUfoodSistema getSistema() {
        return sistema;
    }

    public void mostrarLogin() {
        cartoes.show(conteudo, LOGIN);
    }

    // volta pro login ja com o e-mail preenchido (usado depois de criar a conta)
    public void mostrarLogin(String email) {
        telaLogin.preencherEmail(email);
        mostrarLogin();
    }

    public void mostrarCadastro() {
        cartoes.show(conteudo, CADASTRO);
    }

    // Chamado quando o login da certo.
    // Por enquanto so mostra quem entrou; as telas de cada usuario vem nos proximos commits.
    public void entrar(Usuario usuario) {
        JOptionPane.showMessageDialog(this, "Bem-vindo, " + usuario.getNome() + "!\nVoce entrou como "
                + usuario.tipoDeUsuario() + ".");
        telaLogin.limpar();
    }
}