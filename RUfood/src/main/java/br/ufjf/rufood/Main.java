// Abel Gomes da Silva - 202535040
// André Silva Lopes - 202576022
// Artur Barcelos Damasceno - 202576038
// Lucas Grassano Dias Gonçalves - 202535026

package br.ufjf.rufood;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import br.ufjf.rufood.exceptions.ValidacaoException;
import br.ufjf.rufood.gui.DadosExemplo;
import br.ufjf.rufood.gui.JanelaPrincipal;
import br.ufjf.rufood.service.RUfoodSistema;

// Comeco do programa: cria o sistema, coloca os dados de exemplo e abre a janela.
// A demonstracao antiga, que roda so no terminal, agora esta na classe DemonstracaoTerminal.
public class Main {

    public static void main(String[] args) {
        RUfoodSistema sistema = new RUfoodSistema();
        try {
            DadosExemplo.carregar(sistema);
        } catch (ValidacaoException e) {
            JOptionPane.showMessageDialog(null, "Erro ao carregar os dados de exemplo: " + e.getMessage());
        }
        // no Swing, as janelas devem ser criadas pela thread de eventos (invokeLater)
        SwingUtilities.invokeLater(() -> new JanelaPrincipal(sistema).setVisible(true));
    }
}