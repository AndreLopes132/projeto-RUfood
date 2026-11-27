// Abel Gomes da Silva - 202535040
// André Silva Lopes - 202576022
// Artur Barcelos Damasceno - 202576038
// Lucas Grassano Dias Gonçalves - 202535026

package br.ufjf.rufood.model.cupom;

import java.time.LocalDate;

import br.ufjf.rufood.exceptions.ValidacaoException;

public class CupomPercentual extends Cupom {
    private double percentual;

    public CupomPercentual(String codigo, String idRestaurante, LocalDate validade, double percentual) {
        super(codigo, idRestaurante, validade);
        this.percentual = percentual;
    }

    @Override
    public double calcularDesconto(double subtotal) {
        return subtotal * percentual / 100.0;
    }

    @Override
    public String descricao() {
        return String.format("%.0f%% de desconto", percentual);
    }

    @Override
    public void validar() throws ValidacaoException {
        super.validar();
        if (percentual <= 0 || percentual > 100) {
            throw new ValidacaoException("O percentual de desconto deve estar entre 0 e 100.");
        }
    }

    public double getPercentual() { return percentual; }
}