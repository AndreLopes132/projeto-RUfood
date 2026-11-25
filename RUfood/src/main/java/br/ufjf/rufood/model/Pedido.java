package br.ufjf.rufood.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import br.ufjf.rufood.exceptions.ValidacaoException;

public class Pedido {

    private final String AGUARDANDO_ACEITE = "Aguardando aceite.";
    private final String EM_PREPARO = "Em preparo.";
    private final String EM_ENTREGA = "Em entrega.";
    private final String ENTREGUE = "Entregue.";
    private final String RECUSADO = "Recusado.";

    private int id;
    private Cliente cliente;
    private Restaurante restaurante;
    private Motoboy motoboy; 
    private Endereco enderecoRetirada;
    private Endereco enderecoEntrega;
    private List<Item> itens;
    private String situacao;
    private String codigoEntrega;
    private int distanciaKm;
    private double frete;
    private double desconto;
    private double gorjeta;
    private LocalDateTime dataHora;
    private LocalDateTime dataEntrega;

    public int getID() { return id; }
    public Cliente getCliente() { return cliente; }
    public Restaurante getRestaurante() { return restaurante; }
    public Motoboy getMotoboy() { return motoboy; }
    public Endereco getEnderecoRetirada() { return enderecoRetirada; }
    public Endereco getEnderecoEntrega() { return enderecoEntrega; }
    public String getSituacao() { return situacao; }
    public String getCodigoEntrega() { return codigoEntrega; }
    public int getDistanciaKm() { return distanciaKm; }
    public double getFrete() { return frete; }
    public double getDesconto() { return desconto; }
    public double getGorjeta() { return gorjeta; }
    public LocalDateTime getDataHora() { return dataHora; }
    public LocalDateTime getDataEntrega() { return dataEntrega; }

    public Pedido(int i, Cliente c, Restaurante r, Endereco eRetirada, Endereco eEntrega) {
        
        if (cliente == null || restaurante == null || enderecoRetirada == null || enderecoEntrega == null) {
            throw new IllegalArgumentException("Cliente, restaurante e endereços não podem ser nulos.");
        }

        this.id = i;
        this.cliente = c;
        this.restaurante = r;
        this.enderecoRetirada = copiarEndereco(eRetirada);
        this.enderecoEntrega = copiarEndereco(eEntrega);
        this.itens = new ArrayList<>();
        this.situacao = AGUARDANDO_ACEITE;
        this.codigoEntrega = gerarCodigoEntrega();
        this.distanciaKm = enderecoRetirada.calcularDistancia(enderecoEntrega);
        this.frete = enderecoRetirada.calcularFrete(enderecoEntrega);
        this.dataHora = LocalDateTime.now();
    }

    private static Endereco copiarEndereco(Endereco e) { 
        Endereco prov = new Endereco(e.getLogradouro(), e.getX(), e.getY());
        return prov;
    }

    private static String gerarCodigoEntrega() {
        Random random = new Random();
        int num = random.nextInt(1000);
        String texto = String.valueOf(num);
        return texto;
    }

    public void adicionarItem(String nome, double precoUnitario, int quantidade) throws ValidacaoException {
        // adiciona item na lista
    }

    public void aplicarDesconto(double valor) throws ValidacaoException {
        // autoexplicativo
    }

    public void aceitar() throws ValidacaoException {
        exigirSituacao(AGUARDANDO_ACEITE, "Só é possível aceitar um pedido que está aguardando aceite.");
        situacao = EM_PREPARO;
    }

    public void recusar() throws ValidacaoException {
        exigirSituacao(AGUARDANDO_ACEITE, "Só é possível recusar um pedido que está aguardando aceite.");
        situacao = RECUSADO;
    }

    public void atribuirMotoboy(Motoboy novoMotoboy) throws ValidacaoException {
        // autoexplicativo
    }

    public void iniciarEntrega() throws ValidacaoException {
        exigirSituacao(EM_PREPARO, "Só é possível iniciar a entrega de um pedido que está em preparo.");
        if (motoboy == null) {
            throw new ValidacaoException("Nenhum motoboy assumiu este pedido ainda.");
        }
        situacao = EM_ENTREGA;
    }

    public void encerrarEntrega(String codigoInformado) throws ValidacaoException {
        exigirSituacao(EM_ENTREGA, "Só é possível encerrar a entrega de um pedido que já saiu do restaurante.");
        if (codigoInformado == null || !codigoEntrega.equals(codigoInformado)) {
            throw new ValidacaoException("Código de entrega incorreto.");
        }
        situacao = ENTREGUE;
        dataEntrega = LocalDateTime.now();
    }

    public void darGorjeta(double valor) throws ValidacaoException {
        // autoexplicativo
    }

    private void exigirSituacao(String situacaoEsperada, String mensagemDeErro) throws ValidacaoException {
        if (!situacao.equals(situacaoEsperada)) {
            throw new ValidacaoException(mensagemDeErro);
        }
    }

    public boolean isEmPreparo(){
        return situacao.equals("EM_PREPARO");
    }

    public boolean isAguardandoAceite(){
        return situacao.equals("AGUARDANDO_ACEITE");
    }

    public boolean isEmEntrega(){
        return situacao.equals("EM_ENTREGA");
    }

    public boolean isDisponivelParaEntrega() {
        return isEmPreparo() && motoboy == null;
    }

    public boolean isEmAndamento() {
        return isAguardandoAceite() || isEmPreparo() || isEmEntrega();
    }

    public double getSubtotal() {
        double soma = 0;
        for (Item item : itens) {
            soma += item.getSubtotal();
        }
        return soma;
    }

    public double getValorTotal() {
        return getSubtotal() - desconto + frete;
    }

    public int getVolume() {
        int total = 0;
        for (Item item : itens) {
            total += item.getQuantidade();
        }
        return total;
    }

    public void validar() throws ValidacaoException {
        if (itens.isEmpty()) {
            throw new ValidacaoException("O pedido deve ter pelo menos um item.");
        }
        enderecoRetirada.validar();
        enderecoEntrega.validar();
    }

    @Override
    public String toString() {
        return "Pedido #" + id + " - " + restaurante.getNome() + " - " + situacao;
    }

}
