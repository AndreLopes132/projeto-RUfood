
package br.ufjf.rufood.model.cupom;

import br.ufjf.rufood.exceptions.ValidacaoException;
import br.ufjf.rufood.model.interfaces.Validavel;
import br.ufjf.rufood.service.ValidadorUtil;

import java.time.LocalDate;

public abstract class Cupom implements Validavel {
    protected String codigo;
    protected String idRestaurante;
    protected LocalDate validade;

    protected Cupom(String codigo, String idRestaurante, LocalDate validade) {
        this.codigo = codigo;
        this.idRestaurante = idRestaurante;
        this.validade = validade;
    }

    public abstract double calcularDesconto(double subtotal);

    public abstract String descricao();

    public boolean podeSerUsado(String idRestaurantePedido, LocalDate hoje) {
        boolean mesmoRestaurante = idRestaurante.equals(idRestaurantePedido);
        boolean dentroDaValidade = !hoje.isAfter(validade);
        return mesmoRestaurante && dentroDaValidade;
    }

    @Override
    public void validar() throws ValidacaoException {
        ValidadorUtil.validarTextoObrigatorio(codigo, "Código do cupom");
        ValidadorUtil.validarTextoObrigatorio(idRestaurante, "Restaurante do cupom");
        if (validade == null) {
            throw new ValidacaoException("A data de validade do cupom é obrigatória.");
        }
    }

    public String getCodigo()        { return codigo; }
    public String getIdRestaurante() { return idRestaurante; }
    public LocalDate getValidade()   { return validade; }

    @Override
    public String toString() {
        return codigo + " - " + descricao() + " (válido até " + validade + ")";
    }
}