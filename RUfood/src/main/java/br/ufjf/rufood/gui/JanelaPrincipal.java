// Abel Gomes da Silva - 202535040
// André Silva Lopes - 202576022
// Artur Barcelos Damasceno - 202576038
// Lucas Grassano Dias Gonçalves - 202535026

package br.ufjf.rufood.gui;

import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;

import javax.swing.*;

import br.ufjf.rufood.model.Cliente;
import br.ufjf.rufood.model.Motoboy;
import br.ufjf.rufood.model.Restaurante;
import br.ufjf.rufood.model.Usuario;
import br.ufjf.rufood.service.RUfoodSistema;

// Janela principal do programa. Usa um CardLayout, que funciona como um baralho:
// todas as telas ficam empilhadas e a gente escolhe qual aparece (login, cadastro...).
public class JanelaPrincipal extends JFrame {

    private static final String LOGIN = "login";
    private static final String CADASTRO = "cadastro";
    private static final String USUARIO = "usuario";

    private final RUfoodSistema sistema;
    private final CardLayout cartoes = new CardLayout();
    private final JPanel conteudo = new JPanel(cartoes);
    private final TelaLogin telaLogin;
    private TelaUsuario telaUsuario; // tela de quem esta logado agora

    public JanelaPrincipal(RUfoodSistema sistema) {
        super("RUFood");
        this.sistema = sistema;

        telaLogin = new TelaLogin(this);
        conteudo.add(telaLogin, LOGIN);
        conteudo.add(new TelaCadastro(this), CADASTRO);
        setContentPane(conteudo);

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                salvarDados();
                dispose();
                System.exit(0);
            }
        });

        setMinimumSize(new Dimension(900, 600));
        setSize(1050, 680);
        setLocationRelativeTo(null); // abre no meio da tela
        mostrarLogin();
    }

    public void salvarDados() {
        try {
            sistema.salvarDados();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar os dados: " + ex.getMessage(),
                    "Erro de Persistência", JOptionPane.ERROR_MESSAGE);
        }
    }

    public RUfoodSistema getSistema() {
        return sistema;
    }

    public void mostrarLogin() {
        cartoes.show(conteudo, LOGIN);
    }

    // volta pro login ja com o e-mail preenchido (usado depois de criar a conta)
    public void mostrarLogin(String email) {
        salvarDados(); // acabou de criar uma conta nova, entao ja salva no arquivo
        telaLogin.preencherEmail(email);
        mostrarLogin();
    }

    public void mostrarCadastro() {
        cartoes.show(conteudo, CADASTRO);
    }

    // Chamado quando o login da certo: abre a tela do tipo de usuario que entrou.
    // A variavel e do tipo TelaUsuario (a classe abstrata), mas o objeto e uma
    // TelaCliente, TelaRestaurante ou TelaMotoboy. Isso e polimorfismo.
    public void entrar(Usuario usuario) {
        if (telaUsuario != null) {
            conteudo.remove(telaUsuario);
        }
        telaUsuario = criarTela(usuario);
        conteudo.add(telaUsuario, USUARIO);
        telaUsuario.atualizar();
        cartoes.show(conteudo, USUARIO);
        telaUsuario.mostrarPedidosAguardandoAcao(); // o enunciado pede pra mostrar isso primeiro
    }

    // escolhe qual tela criar de acordo com o tipo do usuario
    private TelaUsuario criarTela(Usuario usuario) {
        if (usuario instanceof Restaurante) {
            return new TelaRestaurante(this, (Restaurante) usuario);
        }
        if (usuario instanceof Motoboy) {
            return new TelaMotoboy(this, (Motoboy) usuario);
        }
        return new TelaCliente(this, (Cliente) usuario);
    }

    // botao Sair: fecha a tela do usuario e volta pro login
    public void sair() {
        salvarDados(); // salva antes de sair (e tambem depois de excluir a conta)
        if (telaUsuario != null) {
            conteudo.remove(telaUsuario);
            telaUsuario = null;
        }
        telaLogin.limpar();
        mostrarLogin();
    }
}