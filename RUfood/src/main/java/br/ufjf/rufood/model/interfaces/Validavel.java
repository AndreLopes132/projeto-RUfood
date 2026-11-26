// Abel Gomes da Silva - 202535040
// André Silva Lopes - 202576022
// Artur Barcelos Damasceno - 202576038
// Lucas Grassano Dias Gonçalves - 202535026

package br.ufjf.rufood.model.interfaces;

import br.ufjf.rufood.exceptions.ValidacaoException;

public interface Validavel {
    public void validar() throws ValidacaoException;
}
