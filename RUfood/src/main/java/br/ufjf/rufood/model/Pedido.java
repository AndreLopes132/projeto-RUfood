package br.ufjf.rufood.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import br.ufjf.rufood.exceptions.ValidacaoException;

public class Pedido {

    private String AGUARDANDO_ACEITE = "Aguardando aceite.";
    private String EM_PREPARO = "Em preparo.";
    private String EM_ENTREGA = "Em entrega.";
    private String ENTREGUE = "Entregue.";
    private String RECUSADO = "Recusado.";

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
        // gera um numero aleatorio
        return "c";
    }

    public void adicionarItem(String nome, double precoUnitario, int quantidade) throws ValidacaoException {
        // adiciona item na lista
    }

    public void aplicarDesconto(double valor) throws ValidacaoException {
        // autoexplicativo
    }

    public void aceitar() throws ValidacaoException {
        // muda situacao do pedido pra aceito
    }

    public void recusar() throws ValidacaoException {
        // muda situacao do pedido pra recusado
    }

    public void atribuirMotoboy(Motoboy novoMotoboy) throws ValidacaoException {
        // autoexplicativo
    }

    public void iniciarEntrega() throws ValidacaoException {
        // muda situacao do pedido pra em entrega
    }

    public void encerrarEntrega(String codigoInformado) throws ValidacaoException {
        // muda situacao do pedido pra entregue
    }

    public void darGorjeta(double valor) throws ValidacaoException {
        // autoexplicativo
    }

    private void exigirSituacao(String situacaoEsperada, String mensagemDeErro) throws ValidacaoException {
        if (!situacao.equals(situacaoEsperada)) {
            throw new ValidacaoException(mensagemDeErro);
        }
    }

    public boolean isDisponivelParaEntrega() {
        // disponivel = aceito pelo restaurante e ainda sem motoboy
        return true;
    }

    public boolean isEmAndamento() {
        // se a situacao é aguardando aceite, em preparo ou em entrega
        return true;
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
        // valida os endereços 
    }

    @Override
    public String toString() {
        return "Pedido #" + id + " - " + restaurante.getNome() + " - " + situacao;
    }

    public class Item {
        // talvez deva ser static
        // talvez possa estar em outro arquivo separado, fiz assim pra me facilitar

        private String nome;
        private double precoUnitario;
        private int quantidade;

        public Item(String n, double p, int q){
            this.nome = n;
            this.precoUnitario = p;
            this.quantidade = q;
        }

        public double getSubtotal() { return precoUnitario * quantidade; }

        public String getNome() { return nome; }
        public double getPrecoUnitario() { return precoUnitario; }
        public int getQuantidade() { return quantidade; }

        @Override
        public String toString() {
            return quantidade + "x " + nome;
        }

    }

}
