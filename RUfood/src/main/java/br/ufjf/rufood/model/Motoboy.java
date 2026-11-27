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

public class Motoboy extends Usuario implements Avaliavel {
    private String cpf;
    private boolean disponivelPraEntrega = false;
    private double freteMinimo;
    private int volumeMaximoDaBag;
    private List<Avaliacao> avaliacoes = new ArrayList<>();

    public Motoboy() {
        super();
    }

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
    public void adicionarAvaliacao(Avaliacao novaAvaliacao) throws ValidacaoException{
        if(novaAvaliacao == null){
            throw new ValidacaoException("Avaliacao invalida.");
        }
        novaAvaliacao.validar();
        if(tipoDeUsuario().equals(novaAvaliacao.getTipoAvaliado()) == false){ //lança exceção quando o tipo da avaliação não é o mesmo do tipo do que está sendo avaliado
            throw new ValidacaoException("Avaliador possui tipo distinto da tentativa de avaliacao.");
        }
        for(Avaliacao avaliacoesJaFeitas : avaliacoes){
            if(avaliacoesJaFeitas.getIdPedidoAvaliado().equals(novaAvaliacao.getIdPedidoAvaliado())){
                throw new ValidacaoException("Tentativa de avaliar o mesmo pedido duas vezes");
            }
        }
        avaliacoes.add(novaAvaliacao);
    }

    public List<Avaliacao> getAvaliacoes(){
        return new ArrayList<>(avaliacoes);
    }

    public List<Pedido> listarPedidosDisponiveis(List<Pedido> todosOsPedidos) {
        List<Pedido> disponiveis = new ArrayList<>();
        if (todosOsPedidos == null) {
            return disponiveis;
        }
        for (Pedido p : todosOsPedidos) {
            if (p.isDisponivelParaEntrega() && aceitaPedido(p.getFrete(), p.getVolume())) {
                disponiveis.add(p);
            }
        }
        return disponiveis;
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
        return TIPO_MOTOBOY;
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
            return this.getNome() + " (novo)";
        }
        return this.getNome() + " " + media;
    }
}
