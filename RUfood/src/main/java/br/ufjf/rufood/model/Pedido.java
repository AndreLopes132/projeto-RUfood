// Abel Gomes da Silva - 202535040
// André Silva Lopes - 202576022
// Artur Barcelos Damasceno - 202576038
// Lucas Grassano Dias Gonçalves - 202535026

package br.ufjf.rufood.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import br.ufjf.rufood.exceptions.SaldoInsuficienteException;
import br.ufjf.rufood.exceptions.ValidacaoException;
import br.ufjf.rufood.model.cupom.Cupom;
import br.ufjf.rufood.service.ValidadorUtil;

public class Pedido {

    // são 'final' porque não vão mudar nunca e são 'static', pois só pertençam a classe Pedido
    private static final String AGUARDANDO_ACEITE = "Aguardando aceite.";
    private static final String EM_PREPARO = "Em preparo.";
    private static final String EM_ENTREGA = "Em entrega.";
    private static final String ENTREGUE = "Entregue.";
    private static final String RECUSADO = "Recusado.";

    private String id;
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
    private Cupom cupom; // cupom usado no pedido (pode ser null)
    private double gorjeta;
    private boolean confirmado; // vira true quando o Cliente confirma e paga o pedido
    private LocalDateTime dataHora;
    private LocalDateTime dataEntrega;

    public String getID() {
        return id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Restaurante getRestaurante() {
        return restaurante;
    }

    public Motoboy getMotoboy() {
        return motoboy;
    }

    public Endereco getEnderecoRetirada() {
        return enderecoRetirada;
    }

    public Endereco getEnderecoEntrega() {
        return enderecoEntrega;
    }

    public String getSituacao() {
        return situacao;
    }

    public String getCodigoEntrega() {
        return codigoEntrega;
    }

    public int getDistanciaKm() {
        return distanciaKm;
    }

    public double getFrete() {
        return frete;
    }

    public double getDesconto() {
        return desconto;
    }

    public Cupom getCupom() {
        return cupom;
    }

    public double getGorjeta() {
        return gorjeta;
    }

    public boolean isConfirmado() {
        return confirmado;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public LocalDateTime getDataEntrega() {
        return dataEntrega;
    }

    public Pedido(String i, Cliente c, Restaurante r, Endereco eRetirada, Endereco eEntrega) {

        if (c == null || r == null || eRetirada == null || eEntrega == null) {
            throw new IllegalArgumentException("Cliente, restaurante e endereços não podem ser nulos.");
        }

        this.id = i;
        this.cliente = c;
        this.restaurante = r;
        this.enderecoRetirada = copiarEndereco(eRetirada);
        this.enderecoEntrega = copiarEndereco(eEntrega);
        this.itens = new ArrayList<>();
        this.situacao = AGUARDANDO_ACEITE;
        this.confirmado = false;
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
        int num = random.nextInt(1000); // gera um numero de 0 a 999
        String texto = String.valueOf(num); // passa o numero pra string
        return texto;
    }

    public void adicionarItem(String nome, double precoUnitario, int quantidade) throws ValidacaoException {

        exigirSituacao(AGUARDANDO_ACEITE,
                "Não é possível alterar os itens de um pedido que já foi aceito ou encerrado.");
        exigirNaoConfirmado("Não é possível alterar os itens de um pedido que já foi confirmado.");

        ValidadorUtil.validarTextoObrigatorio(nome, "Nome do item");

        if (precoUnitario <= 0) {
            throw new ValidacaoException("O preço do item deve ser positivo.");
        }

        if (quantidade <= 0) {
            throw new ValidacaoException("A quantidade do item deve ser positiva.");
        }

        itens.add(new Item(nome, precoUnitario, quantidade));

        // Se o cliente já aplicou um cupom, o desconto precisa ser recalculado,
        // porque ele depende do valor dos itens (ex.: 15% de R$ 20 é diferente de 15% de R$ 40).
        if (cupom != null) {
            desconto = cupom.calcularDesconto(getSubtotal());
        }
    }

    // Adiciona um item escolhido no cardápio do restaurante (sobrecarga do método acima).
    // Só aceita itens que são deste restaurante e que estão disponíveis para compra.
    public void adicionarItem(ItemCardapio itemCardapio, int quantidade) throws ValidacaoException {
        if (itemCardapio == null) {
            throw new ValidacaoException("Item do cardápio inválido.");
        }

        // procura o item no cardápio do restaurante do pedido; se não for dele, lança exceção.
        // Usa o item guardado no restaurante, assim o preço e a disponibilidade são sempre os atuais.
        ItemCardapio doCardapio = restaurante.buscarItemCardapio(itemCardapio.getID());

        if (!doCardapio.isItemDisponivel()) {
            throw new ValidacaoException("O item " + doCardapio.getNome() + " não está disponível para compra.");
        }

        // reaproveita o método acima, que já valida situação, confirmação, nome, preço e quantidade
        adicionarItem(doCardapio.getNome(), doCardapio.getPreco(), quantidade);
    }

    public void aplicarDesconto(double valor) throws ValidacaoException {

        exigirSituacao(AGUARDANDO_ACEITE,
                "Não é possível aplicar desconto em um pedido que já foi aceito ou encerrado.");
        exigirNaoConfirmado("Não é possível aplicar desconto em um pedido que já foi confirmado.");

        if (valor < 0) {
            throw new ValidacaoException("O desconto não pode ser negativo.");
        }

        if (valor > getSubtotal()) {
            throw new ValidacaoException("O desconto não pode ser maior que o valor dos itens.");
        }

        this.desconto = valor;
    }

    // Aplica um cupom ao pedido. O cupom decide quanto vale o desconto
    // (polimorfismo):
    // pode ser um CupomValorFixo ou um CupomPercentual, e o Pedido não precisa
    // saber qual.
    public void aplicarCupom(Cupom cupom) throws ValidacaoException {
        if (cupom == null) {
            throw new ValidacaoException("Cupom inválido.");
        }
        if (!cupom.podeSerUsado(restaurante.getId(), LocalDate.now())) {
            throw new ValidacaoException("Cupom expirado ou não pertence a este restaurante.");
        }
        aplicarDesconto(cupom.calcularDesconto(getSubtotal()));
        this.cupom = cupom;
    }

    // Confirma o pedido: o Cliente paga o valor total com o saldo dele.
    // Se o saldo não for suficiente, o Cliente lança SaldoInsuficienteException
    // e o pedido não é confirmado.
    public void confirmar() throws ValidacaoException, SaldoInsuficienteException {
        exigirSituacao(AGUARDANDO_ACEITE, "Só é possível confirmar um pedido que está aguardando aceite.");
        exigirNaoConfirmado("Este pedido já foi confirmado.");
        validar(); // o pedido precisa ter pelo menos um item e endereços válidos

        cliente.pagar(getValorTotal()); // se der erro aqui, a linha de baixo não roda
        confirmado = true;
    }

    public void aceitar() throws ValidacaoException {
        exigirSituacao(AGUARDANDO_ACEITE, "Só é possível aceitar um pedido que está aguardando aceite.");
        exigirConfirmado("O restaurante só pode aceitar um pedido que já foi confirmado e pago.");
        situacao = EM_PREPARO;
    }

    // Recusa o pedido e devolve ao Cliente o valor que ele pagou.
    public void recusar() throws ValidacaoException {
        exigirSituacao(AGUARDANDO_ACEITE, "Só é possível recusar um pedido que está aguardando aceite.");
        exigirConfirmado("O restaurante só pode recusar um pedido que já foi confirmado e pago.");
        cliente.reembolsar(getValorTotal());
        situacao = RECUSADO;
    }

    public void atribuirMotoboy(Motoboy novoMotoboy) throws ValidacaoException {

        if (novoMotoboy == null) {
            throw new IllegalArgumentException("O motoboy não pode ser nulo.");
        }

        exigirSituacao(EM_PREPARO, "Só é possível assumir pedidos que já foram aceitos pelo restaurante.");

        if (motoboy != null) {
            throw new ValidacaoException("Este pedido já foi assumido por um motoboy.");
        }

        this.motoboy = novoMotoboy;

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

        // guarda a entrega no histórico do Motoboy, para aparecer no extrato dele
        motoboy.registrarEntrega(new Entrega(id, enderecoEntrega.getLogradouro(), distanciaKm, frete, dataEntrega));
    }

    public void darGorjeta(double valor) throws ValidacaoException, SaldoInsuficienteException {

        exigirSituacao(ENTREGUE, "A gorjeta só pode ser dada depois que o pedido for entregue.");

        if (valor <= 0) {
            throw new ValidacaoException("O valor da gorjeta deve ser positivo.");
        }

        if (gorjeta > 0) {
            throw new ValidacaoException("A gorjeta deste pedido já foi dada.");
        }

        cliente.pagar(valor);
        this.gorjeta = valor;

        // a gorjeta também entra no extrato do Motoboy que fez a entrega
        motoboy.registrarGorjeta(id, valor);
    }

    private void exigirSituacao(String situacaoEsperada, String mensagemDeErro) throws ValidacaoException {
        if (!situacao.equals(situacaoEsperada)) {
            throw new ValidacaoException(mensagemDeErro);
        }
    }

    private void exigirConfirmado(String mensagemDeErro) throws ValidacaoException {
        if (!confirmado) {
            throw new ValidacaoException(mensagemDeErro);
        }
    }

    private void exigirNaoConfirmado(String mensagemDeErro) throws ValidacaoException {
        if (confirmado) {
            throw new ValidacaoException(mensagemDeErro);
        }
    }

    public boolean isEmPreparo() {
        return situacao.equals(EM_PREPARO);
    }

    public boolean isAguardandoAceite() {
        return situacao.equals(AGUARDANDO_ACEITE);
    }

    public boolean isEmEntrega() {
        return situacao.equals(EM_ENTREGA);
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

    // Monta o resumo que o Cliente vê antes de confirmar o pedido:
    // itens, desconto, frete e total, cada um em uma linha.
    public String gerarResumo() {
        String resumo = "Pedido #" + id + " - " + restaurante.getNome() + "\n";
        for (Item item : itens) {
            resumo += String.format("  %s ...... R$ %.2f%n", item, item.getSubtotal());
        }
        resumo += String.format("Itens: R$ %.2f%n", getSubtotal());
        if (cupom != null) {
            resumo += String.format("Desconto (%s): - R$ %.2f%n", cupom.getCodigo(), desconto);
        }
        resumo += String.format("Frete (%d km): R$ %.2f%n", distanciaKm, frete);
        resumo += String.format("TOTAL: R$ %.2f", getValorTotal());
        return resumo;
    }

    public boolean isEntregue() {
        return situacao.equals(ENTREGUE);
    }

    @Override
    public String toString() {
        return "Pedido #" + id + " - " + restaurante.getNome() + " - " + situacao;
    }


    // Reconecta os usuários reais da lista do sistema após carregar do arquivo JSON
    public void religarUsuarios(Cliente clienteReal, Restaurante restauranteReal, Motoboy motoboyReal) {
        if (clienteReal != null) {
            this.cliente = clienteReal;
        }
        if (restauranteReal != null) {
            this.restaurante = restauranteReal;
        }
        if (motoboyReal != null) {
            this.motoboy = motoboyReal;
        }
    }
}