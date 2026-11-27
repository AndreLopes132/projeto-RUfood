// Abel Gomes da Silva - 202535040
// André Silva Lopes - 202576022
// Artur Barcelos Damasceno - 202576038
// Lucas Grassano Dias Gonçalves - 202535026

package br.ufjf.rufood.model;

import br.ufjf.rufood.exceptions.ValidacaoException;
import br.ufjf.rufood.model.interfaces.Identificavel;
import br.ufjf.rufood.model.interfaces.Validavel;

public class Avaliacao implements Validavel, Identificavel {
    private String id;
    private String idPedidoAvaliado;
    private String idAvaliador;
    private String idCliente;
    private String tipoAvaliado;
    private int nota;
    private String comentario;

    public Avaliacao(String id, String idPedidoAvaliado, String idAvaliador, String idCliente, String tipoAvaliado, int nota, String comentario) {
        this.id = id;
        this.idPedidoAvaliado = idPedidoAvaliado;
        this.idAvaliador = idAvaliador;
        this.idCliente = idCliente;
        this.tipoAvaliado = tipoAvaliado;
        this.nota = nota;
        this.comentario = comentario;
    }

    @Override
    public String getId() { return id;}

    public String getIdPedidoAvaliado() { return idPedidoAvaliado;}

    public String getIdAvaliador() { return idAvaliador;}

    public String getIdCliente() { return idCliente;}

    public String getTipoAvaliado() { return tipoAvaliado;}

    public int getNota() { return nota;}

    public String getComentario() { return comentario;}

    @Override
    public void validar() throws ValidacaoException {
        if(nota < 1 || nota > 5)
            throw new ValidacaoException("O valor deve ser entre 1 e 5");
    }

}
