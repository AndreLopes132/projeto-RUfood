
package br.ufjf.rufood.model.cupom;

import br.ufjf.rufood.exceptions.ValidacaoException;
import java.time.LocalDate;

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