package br.ufjf.rufood.model.interfaces;

import br.ufjf.rufood.exceptions.ValidacaoException;

public interface Validavel {
    public void validar() throws ValidacaoException;
}
