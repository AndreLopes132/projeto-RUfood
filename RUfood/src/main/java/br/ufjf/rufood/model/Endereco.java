// Abel Gomes da Silva - 202535040
// André Silva Lopes - 202576022
// Artur Barcelos Damasceno - 202576038
// Lucas Grassano Dias Gonçalves - 202535026

package br.ufjf.rufood.model;

import br.ufjf.rufood.exceptions.ValidacaoException;
import br.ufjf.rufood.model.interfaces.Validavel;
import br.ufjf.rufood.service.ValidadorUtil;

public class Endereco implements Validavel {
    private String logradouro;
    private int x;
    private int y;

    public Endereco() {}

    public Endereco(String logradouro, int x, int y) {
        this.logradouro = logradouro;
        this.x = x;
        this.y = y;
    }

    public int calcularDistancia(Endereco e) {
        if(e == null) {
            throw new IllegalArgumentException("O endereço não pode ser nulo.");
        }

        return Math.abs(this.x - e.getX()) + Math.abs(this.y - e.getY());
    }

    public double calcularFrete(Endereco e) {
        int distanciaKm = calcularDistancia(e);
        return 5.00 + (1.50 * distanciaKm);
    }

    @Override
    public void validar() throws ValidacaoException {
        ValidadorUtil.validarTextoObrigatorio(logradouro, "Logradouro");
    }

    public String getLogradouro() { return logradouro; }
    public int getX() { return x; }
    public int getY() { return y; }

    public void setLogradouro(String novoLogradouro) { this.logradouro = novoLogradouro; }
    public void setX(int novoX) { this.x = novoX; }
    public void setY(int novoY) { this.y = novoY; }

    @Override
    public String toString() {
        return logradouro + " (" + x + ", " + y + ")";
    }
}
