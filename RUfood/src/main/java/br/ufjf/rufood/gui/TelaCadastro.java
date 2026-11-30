// Abel Gomes da Silva - 202535040
// André Silva Lopes - 202576022
// Artur Barcelos Damasceno - 202576038
// Lucas Grassano Dias Gonçalves - 202535026

package br.ufjf.rufood.gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import br.ufjf.rufood.exceptions.ValidacaoException;
import br.ufjf.rufood.model.Cliente;
import br.ufjf.rufood.model.Endereco;
import br.ufjf.rufood.model.Motoboy;
import br.ufjf.rufood.model.Restaurante;
import br.ufjf.rufood.model.Usuario;

// Tela de criar conta.
// Nome, e-mail, senha e endereco aparecem sempre. O resto muda conforme o tipo escolhido
// (CPF pro cliente; CNPJ, tipo de comida etc. pro restaurante; preferencias pro motoboy).
public class TelaCadastro extends JPanel {

    private final JanelaPrincipal janela;

    private final JComboBox<String> tipo = new JComboBox<>(
            new String[] { Usuario.TIPO_CLIENTE, Usuario.TIPO_RESTAURANTE, Usuario.TIPO_MOTOBOY });

    // campos que todo usuario tem
    private final JTextField nome = new JTextField();
    private final JTextField email = new JTextField();
    private final JPasswordField senha = new JPasswordField();
    private final JTextField logradouro = new JTextField();
    private final JTextField x = new JTextField("0");
    private final JTextField y = new JTextField("0");

    // so do cliente
    private final JTextField cpfCliente = new JTextField();
    // so do restaurante
    private final JTextField cnpj = new JTextField();
    private final JTextField tipoComida = new JTextField();
    private final JTextField horario = new JTextField();
    private final JTextField limitePedidos = new JTextField("5");
    // so do motoboy
    private final JTextField cpfMotoboy = new JTextField();
    private final JTextField freteMinimo = new JTextField("5.00");
    private final JTextField volumeMaximo = new JTextField("10");

    private final CardLayout cartoesEspecificos = new CardLayout();
    private final JPanel camposEspecificos = new JPanel(cartoesEspecificos);

    public TelaCadastro(JanelaPrincipal janela) {
        this.janela = janela;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 120, 20, 120));

        JLabel titulo = new JLabel("Criar conta");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 24f));
        add(titulo, BorderLayout.NORTH);

        JPanel comuns = new JPanel(new GridLayout(0, 2, 8, 8));
        comuns.add(new JLabel("Tipo de conta"));
        comuns.add(tipo);
        comuns.add(new JLabel("Nome"));
        comuns.add(nome);
        comuns.add(new JLabel("E-mail"));
        comuns.add(email);
        comuns.add(new JLabel("Senha"));
        comuns.add(senha);
        comuns.add(new JLabel("Endereco (logradouro)"));
        comuns.add(logradouro);
        comuns.add(new JLabel("Coordenada X (km)"));
        comuns.add(x);
        comuns.add(new JLabel("Coordenada Y (km)"));
        comuns.add(y);

        camposEspecificos.add(montarCampos("CPF", cpfCliente), Usuario.TIPO_CLIENTE);
        camposEspecificos.add(montarCampos("CNPJ", cnpj, "Tipo de comida", tipoComida,
                        "Horario de funcionamento", horario, "Limite de pedidos em andamento", limitePedidos),
                Usuario.TIPO_RESTAURANTE);
        camposEspecificos.add(montarCampos("CPF", cpfMotoboy, "Frete minimo aceito (R$)", freteMinimo,
                "Volume maximo da entrega (itens)", volumeMaximo), Usuario.TIPO_MOTOBOY);
        // quando troca o tipo, mostra os campos daquele tipo
        tipo.addActionListener(e -> cartoesEspecificos.show(camposEspecificos, (String) tipo.getSelectedItem()));

        JPanel centro = new JPanel(new BorderLayout(10, 10));
        centro.add(comuns, BorderLayout.NORTH);
        centro.add(camposEspecificos, BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);

        JButton botaoCadastrar = new JButton("Cadastrar");
        JButton botaoVoltar = new JButton("Voltar");
        botaoCadastrar.addActionListener(e -> cadastrar());
        botaoVoltar.addActionListener(e -> janela.mostrarLogin());
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botoes.add(botaoVoltar);
        botoes.add(botaoCadastrar);
        add(botoes, BorderLayout.SOUTH);
    }

    // recebe pares (texto do rotulo, campo) e monta um painel com eles lado a lado
    private JPanel montarCampos(Object... rotulosECampos) {
        JPanel campos = new JPanel(new GridLayout(0, 2, 8, 8));
        for (int i = 0; i < rotulosECampos.length; i += 2) {
            campos.add(new JLabel((String) rotulosECampos[i]));
            campos.add((JTextField) rotulosECampos[i + 1]);
        }
        JPanel painel = new JPanel(new BorderLayout());
        painel.add(campos, BorderLayout.NORTH);
        return painel;
    }

    private void cadastrar() {
        try {
            Usuario novo = criarUsuario();
            janela.getSistema().cadastrarUsuario(novo); // aqui ele valida tudo e gera o id
            JOptionPane.showMessageDialog(this, "Conta criada! Agora e so entrar.");
            limpar();
            janela.mostrarLogin(novo.getEmail());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Preencha os campos numericos com numeros (ex.: 5 ou 5.50).",
                    "Cadastro", JOptionPane.WARNING_MESSAGE);
        } catch (ValidacaoException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Cadastro", JOptionPane.WARNING_MESSAGE);
        }
    }

    // cria o objeto certo (Cliente, Restaurante ou Motoboy) de acordo com o tipo escolhido
    private Usuario criarUsuario() {
        Endereco endereco = new Endereco(logradouro.getText().trim(),
                Integer.parseInt(x.getText().trim()), Integer.parseInt(y.getText().trim()));
        String senhaDigitada = new String(senha.getPassword());
        String escolhido = (String) tipo.getSelectedItem();

        if (Usuario.TIPO_RESTAURANTE.equals(escolhido)) {
            return new Restaurante(null, nome.getText().trim(), email.getText().trim(), senhaDigitada, endereco,
                    cnpj.getText().trim(), horario.getText().trim(),
                    Integer.parseInt(limitePedidos.getText().trim()), tipoComida.getText().trim());
        }
        if (Usuario.TIPO_MOTOBOY.equals(escolhido)) {
            return new Motoboy(null, nome.getText().trim(), email.getText().trim(), senhaDigitada, endereco,
                    cpfMotoboy.getText().trim(), Double.parseDouble(freteMinimo.getText().trim().replace(',', '.')),
                    Integer.parseInt(volumeMaximo.getText().trim()));
        }
        return new Cliente(null, nome.getText().trim(), email.getText().trim(), senhaDigitada, endereco,
                cpfCliente.getText().trim());
    }

    private void limpar() {
        JTextField[] campos = { nome, email, logradouro, cpfCliente, cnpj, tipoComida, horario, cpfMotoboy };
        for (JTextField campo : campos) {
            campo.setText("");
        }
        senha.setText("");
    }
}