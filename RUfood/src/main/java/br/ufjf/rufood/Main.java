// Abel Gomes da Silva - 202535040
// André Silva Lopes - 202576022
// Artur Barcelos Damasceno - 202576038
// Lucas Grassano Dias Gonçalves - 202535026

package br.ufjf.rufood;

import java.io.IOException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import br.ufjf.rufood.exceptions.ValidacaoException;
import br.ufjf.rufood.gui.DadosExemplo;
import br.ufjf.rufood.gui.JanelaPrincipal;
import br.ufjf.rufood.service.RUfoodSistema;

public class Main {

    public static void main(String[] args) {
        RUfoodSistema sistema = iniciarSistema();
        SwingUtilities.invokeLater(() -> new JanelaPrincipal(sistema).setVisible(true));
    }

    // Se ja existe o arquivo dados/rufood.json, carrega dele.
    // Se nao existe (primeira vez que roda), cria os dados de exemplo e ja salva.
    private static RUfoodSistema iniciarSistema() {
        RUfoodSistema sistema = new RUfoodSistema();
        try {
            if (sistema.temArquivoSalvo()) {
                sistema.carregarDados();
                return sistema;
            }
        } catch (IOException | RuntimeException e) {
            // RuntimeException pega o caso do arquivo estar estragado (a Gson lanca JsonSyntaxException).
            // Nesse caso o programa nao fecha: avisa e comeca de novo com os dados de exemplo.
            JOptionPane.showMessageDialog(null, "Nao foi possivel ler o arquivo de dados ("
                    + e.getMessage() + ").\nO programa vai comecar com os dados de exemplo.");
            sistema = new RUfoodSistema();
        }

        try {
            DadosExemplo.carregar(sistema);
            sistema.salvarDados();
        } catch (ValidacaoException | IOException e) {
            JOptionPane.showMessageDialog(null, "Erro ao criar os dados de exemplo: " + e.getMessage());
        }
        return sistema;
    }
}