// Abel Gomes da Silva - 202535040
// André Silva Lopes - 202576022
// Artur Barcelos Damasceno - 202576038
// Lucas Grassano Dias Gonçalves - 202535026

package br.ufjf.rufood.model.cupom;

import java.time.LocalDate;

import br.ufjf.rufood.exceptions.ValidacaoException;

public class CupomValorFixo extends Cupom {
    private double valor;

    public CupomValorFixo(String codigo, String idRestaurante, LocalDate validade, double valor) {
        super(codigo, idRestaurante, validade);
        this.valor = valor;
    }

    @Override
    public double calcularDesconto(double subtotal) {
        return Math.min(valor, subtotal);
    }

    @Override
    public String descricao() {
        return String.format("R$ %.2f de desconto", valor);
    }

    @Override
    public void validar() throws ValidacaoException {
        super.validar();
        if (valor <= 0) {
            throw new ValidacaoException("O valor do desconto deve ser positivo.");
        }
    }

    public double getValor() { return valor; }
}