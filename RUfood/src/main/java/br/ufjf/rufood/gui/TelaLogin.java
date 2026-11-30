// Abel Gomes da Silva - 202535040
// André Silva Lopes - 202576022
// Artur Barcelos Damasceno - 202576038
// Lucas Grassano Dias Gonçalves - 202535026

package br.ufjf.rufood.gui;

import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import br.ufjf.rufood.exceptions.ValidacaoException;
import br.ufjf.rufood.model.Usuario;

// Tela de login: e-mail, senha e os botoes de entrar e de criar conta.
public class TelaLogin extends JPanel {

    private final JanelaPrincipal janela;
    private final JTextField campoEmail = new JTextField(22);
    private final JPasswordField campoSenha = new JPasswordField(22);

    public TelaLogin(JanelaPrincipal janela) {
        this.janela = janela;
        setLayout(new GridBagLayout()); // deixa o formulario centralizado

        JLabel titulo = new JLabel("RUFood", SwingConstants.CENTER);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 32f));
        JLabel subtitulo = new JLabel("Entre com o seu e-mail e senha", SwingConstants.CENTER);

        JButton botaoEntrar = new JButton("Entrar");
        JButton botaoCadastro = new JButton("Criar conta");
        JLabel dica = new JLabel("<html><center>Contas de exemplo (senha 123):<br>"
                + "cliente@rufood.com &nbsp; restaurante@rufood.com<br>"
                + "pizzaria@rufood.com &nbsp; motoboy@rufood.com</center></html>", SwingConstants.CENTER);

        // o que cada botao faz quando e clicado
        botaoEntrar.addActionListener(e -> entrar());
        campoSenha.addActionListener(e -> entrar()); // apertar Enter na senha tambem entra
        botaoCadastro.addActionListener(e -> janela.mostrarCadastro());

        // um componente embaixo do outro, todos na coluna 0
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(6, 6, 6, 6);
        add(titulo, c);
        add(subtitulo, c);
        add(new JLabel("E-mail"), c);
        add(campoEmail, c);
        add(new JLabel("Senha"), c);
        add(campoSenha, c);
        add(botaoEntrar, c);
        add(botaoCadastro, c);
        c.insets = new Insets(24, 6, 6, 6);
        add(dica, c);
    }

    private void entrar() {
        try {
            String senha = new String(campoSenha.getPassword());
            Usuario usuario = janela.getSistema().fazerLogin(campoEmail.getText().trim(), senha);
            janela.entrar(usuario);
        } catch (ValidacaoException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Login", JOptionPane.WARNING_MESSAGE);
        }
    }

    public void preencherEmail(String email) {
        campoEmail.setText(email);
        campoSenha.setText("");
    }

    public void limpar() {
        preencherEmail("");
    }
}