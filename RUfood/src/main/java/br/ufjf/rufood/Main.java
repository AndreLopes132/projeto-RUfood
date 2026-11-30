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
        RUfoodSistema sistema = new RUfoodSistema();
        try {
            if (sistema.temArquivoSalvo()) {
                sistema.carregarDados();
            } else {
                DadosExemplo.carregar(sistema);
                sistema.salvarDados();
            }
        } catch (ValidacaoException | IOException e) {
            JOptionPane.showMessageDialog(null, "Erro ao carregar dados do sistema: " + e.getMessage());
        }

        SwingUtilities.invokeLater(() -> new JanelaPrincipal(sistema).setVisible(true));
    }
}