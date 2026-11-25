package br.ufjf.rufood.model;

import br.ufjf.rufood.service.ValidadorUtil;
import br.ufjf.rufood.exceptions.ValidacaoException;

public class Motoboy extends Usuario {
    private String cpf;
    private boolean disponivelPraEntrega = false;
    private double freteMinimo;
    private int volumeMaximoDaBag;

    public Motoboy(String id, String nome, String email, String senha, Endereco endereco, String cpf, double freteMinimo, int volumeMaximoDaBag) {
        super(id, nome, email, senha, endereco);
        this.cpf = cpf;
        this.freteMinimo = freteMinimo;
        this.volumeMaximoDaBag = volumeMaximoDaBag;
    }
    public void ficarDisponivel(){ disponivelPraEntrega = true;}
    public void ficarIndisponivel(){ disponivelPraEntrega = false;}

    public String getCpf() {
        return cpf;
    }

    public boolean isDisponivelPraEntrega() {
        return disponivelPraEntrega;
    }

    public double getFreteMinimo() {
        return freteMinimo;
    }

    public int getVolumeMaximoDaBag() {
        return volumeMaximoDaBag;
    }
    public void setFreteMinimo(double valor) throws ValidacaoException{
        if(valor<0){
            throw new ValidacaoException("Valor do frete invalido");
        }
        else{
            freteMinimo = valor;
        }
    }
    public void setVolumeMaximoDaBag(int volume) throws ValidacaoException{
        if(volume<=0){
            throw new ValidacaoException("Volume maximo da mochila invalido.");
        }
        else{
            volumeMaximoDaBag = volume;
        }
    }
    public boolean aceitaPedido(double frete, int volume){
        return disponivelPraEntrega && frete >= freteMinimo && volume <= volumeMaximoDaBag;
    }
    @Override
    public void validar() throws ValidacaoException {
        super.validar();
        if(ValidadorUtil.isCpfValido(this.cpf) == false){
            throw new ValidacaoException("CPF do motoboy invalido.");
        }
        if(freteMinimo < 0){
            throw new ValidacaoException("Frete minimo com valor invalido.");
        }
        if(volumeMaximoDaBag <= 0){
            throw new ValidacaoException("Volume maximo da mochila do motoboy invalido.");
        }
    }
    @Override
    public String tipoDeUsuario() {
        return tipo_motoboy;
    }
}
