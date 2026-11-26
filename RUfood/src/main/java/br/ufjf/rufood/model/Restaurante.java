// Abel Gomes da Silva - 202535040
// André Silva Lopes - 202576022
// Artur Barcelos Damasceno - 202576038
// Lucas Grassano Dias Gonçalves - 202535026

package br.ufjf.rufood.model;
import java.util.ArrayList;
import java.util.List;

import br.ufjf.rufood.exceptions.ValidacaoException;
import br.ufjf.rufood.model.interfaces.Avaliavel;
import br.ufjf.rufood.service.ValidadorUtil;

public class Restaurante extends Usuario implements Avaliavel {
    private String cnpj;
    private String tipoComida;
    private String horarioDeFuncionamento;
    private boolean restauranteAberto = false;
    private int limitePedidos;
    private List<Avaliacao> avaliacoes = new ArrayList<>();

    public Restaurante(String id, String nome, String email, String senha, Endereco endereco, String cnpj, String horarioDeFuncionamento, int limitePedidos, String
                       tipoDeComida) {
        super(id, nome, email, senha, endereco);
        this.cnpj = cnpj;
        this.horarioDeFuncionamento = horarioDeFuncionamento;
        this.limitePedidos = limitePedidos;
        this.tipoComida = tipoDeComida;
    }
    public void abrirRestaurante(){
        restauranteAberto = true;
    }
    public void fecharRestaurante(){
        restauranteAberto = false;
    }
    public boolean aceitaNovosPedidos(int pedidosEmAndamento){
        return (limitePedidos > pedidosEmAndamento && restauranteAberto==true);
    }

    public String getCnpj() {
        return cnpj;
    }

    public String getTipoComida() {
        return tipoComida;
    }

    public String getHorarioDeFuncionamento() {
        return horarioDeFuncionamento;
    }

    public boolean isRestauranteAberto() {
        return restauranteAberto;
    }

    public int getLimitePedidos() {
        return limitePedidos;
    }

    //não tem setCNPJ pelo mesmo motivo que cliente não tem setCPF

    public void setTipoComida(String tipoComida) throws ValidacaoException{
        ValidadorUtil.validarTextoObrigatorio(tipoComida, "Tipo de comida"); //se o texto apresentar algum erro já lança exceção
        this.tipoComida = tipoComida;
    }
    public void setLimitePedidos(int limiteDePedidos) throws ValidacaoException{
        if(limiteDePedidos <= 0){
            throw new ValidacaoException("Limite de pedidos invalido.");
        }
        else{
            this.limitePedidos = limiteDePedidos;
        }
    }
    //restaurante pode querer mudar o turno por causa de feriado ou qualquer coisa assim
    public void setHorarioDeFuncionamento(String horario) throws ValidacaoException{
        ValidadorUtil.validarTextoObrigatorio(horario, "Horario de funcionamento do restaurante");
        this.horarioDeFuncionamento = horario;
    }

    @Override
    public void validar() throws ValidacaoException{
        super.validar();
        ValidadorUtil.validarTextoObrigatorio(tipoComida, "Tipo de comida");
        ValidadorUtil.validarTextoObrigatorio(horarioDeFuncionamento, "Horario de funcionamento");
        if(ValidadorUtil.isCnpjValido(this.cnpj) == false){
            throw new ValidacaoException("CNPJ invalido.");
        }
        if(limitePedidos <= 0){
            throw new ValidacaoException("Limite de pedidos invalido.");
        }
    }
    @Override
    public String tipoDeUsuario() {
        return tipo_restaurante;
    }

    @Override
    public double calcularMediaDasNotas() {
        if(avaliacoes.isEmpty()) {
            return 0.0;
        }
        int somaNotas = 0;
        for (Avaliacao avaliacao : avaliacoes) {
            somaNotas += avaliacao.getNota();
        }
        return (double) somaNotas / avaliacoes.size();
    }

    @Override
    public String getNomeComNota() {
        double media = calcularMediaDasNotas();
        if(media == 0.0) {
            return this.getNome() + "(Cliente novo)";
        }
        return this.getNome() + " " + media;
    }
}
