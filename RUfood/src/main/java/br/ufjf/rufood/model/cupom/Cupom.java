// Abel Gomes da Silva - 202535040
// André Silva Lopes - 202576022
// Artur Barcelos Damasceno - 202576038
// Lucas Grassano Dias Gonçalves - 202535026

package br.ufjf.rufood.model.cupom;

import java.time.LocalDate;

import br.ufjf.rufood.exceptions.ValidacaoException;
import br.ufjf.rufood.model.interfaces.Validavel;
import br.ufjf.rufood.service.ValidadorUtil;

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
        if (idRestaurante == null || validade == null || hoje == null) {
            return false;
        }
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