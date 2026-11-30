// Abel Gomes da Silva - 202535040
// André Silva Lopes - 202576022
// Artur Barcelos Damasceno - 202576038
// Lucas Grassano Dias Gonçalves - 202535026

package br.ufjf.rufood.model;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import br.ufjf.rufood.exceptions.ValidacaoException;
import br.ufjf.rufood.model.cupom.Cupom;
import br.ufjf.rufood.model.interfaces.Avaliavel;
import br.ufjf.rufood.service.ValidadorUtil;

public class Restaurante extends Usuario implements Avaliavel {
    private String cnpj;
    private String tipoComida;
    private String horarioDeFuncionamento;
    private boolean restauranteAberto = false;
    private int limitePedidos;
    private List<Avaliacao> avaliacoes = new ArrayList<>();
    private List<ItemCardapio> cardapio = new ArrayList<>(); // itens vendidos pelo restaurante
    private List<Cupom> cupons = new ArrayList<>(); // cupons de desconto criados pelo restaurante

    public Restaurante() {
        super();
    }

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

    // ===================== CARDÁPIO =====================

    // Cadastra um item novo no cardápio.
    // Valida os dados do item e não deixa cadastrar dois itens com o mesmo id.
    public void adicionarItemCardapio(ItemCardapio item) throws ValidacaoException {
        if (item == null) {
            throw new ValidacaoException("Item do cardapio invalido.");
        }
        item.validar();
        for (ItemCardapio existente : cardapio) {
            if (existente.getID().equals(item.getID())) {
                throw new ValidacaoException("Ja existe um item com o id " + item.getID() + " no cardapio.");
            }
        }
        cardapio.add(item);
    }

    // Procura um item pelo id. Se não achar, lança exceção.
    public ItemCardapio buscarItemCardapio(String idItem) throws ValidacaoException {
        for (ItemCardapio item : cardapio) {
            if (item.getID().equals(idItem)) {
                return item;
            }
        }
        throw new ValidacaoException("Item nao encontrado no cardapio.");
    }

    // Remove um item do cardápio pelo id.
    public void removerItemCardapio(String idItem) throws ValidacaoException {
        ItemCardapio item = buscarItemCardapio(idItem);
        cardapio.remove(item);
    }

    // Devolve uma cópia da lista, para ninguém de fora mexer no cardápio sem passar pelos métodos acima.
    public List<ItemCardapio> getCardapio() {
        return new ArrayList<>(cardapio);
    }

    // Edita os dados de um item que já está no cardápio.
    // Primeiro valida tudo usando um item temporário, assim o item só muda se todos os dados estiverem certos.
    public void editarItemCardapio(String idItem, String nome, String descricao, double preco, String secao) throws ValidacaoException {
        ItemCardapio item = buscarItemCardapio(idItem);
        new ItemCardapio(idItem, nome, descricao, preco, secao).validar();
        item.setNome(nome);
        item.setDescricao(descricao);
        item.setPreco(preco);
        item.setSecao(secao);
    }

    // Devolve só os itens de uma seção (ex.: "Combos", "Sobremesas").
    public List<ItemCardapio> getItensDaSecao(String secao) {
        List<ItemCardapio> resultado = new ArrayList<>();
        for (ItemCardapio item : cardapio) {
            if (item.getSecao().equalsIgnoreCase(secao)) {
                resultado.add(item);
            }
        }
        return resultado;
    }

    // Devolve os pratos do dia, que aparecem em destaque para o Cliente.
    public List<ItemCardapio> getPratosDoDia() {
        List<ItemCardapio> resultado = new ArrayList<>();
        for (ItemCardapio item : cardapio) {
            if (item.isEhPratoDoDia()) {
                resultado.add(item);
            }
        }
        return resultado;
    }

    // Devolve só os itens disponíveis para compra (os únicos que o Cliente pode pôr no pedido).
    public List<ItemCardapio> getItensDisponiveis() {
        List<ItemCardapio> resultado = new ArrayList<>();
        for (ItemCardapio item : cardapio) {
            if (item.isItemDisponivel()) {
                resultado.add(item);
            }
        }
        return resultado;
    }

    // ===================== CUPONS =====================

    // Cadastra um cupom criado pelo restaurante.
    // O cupom precisa ser válido, ser deste restaurante, não estar vencido e ter um código que ainda não existe.
    public void adicionarCupom(Cupom cupom) throws ValidacaoException {
        if (cupom == null) {
            throw new ValidacaoException("Cupom invalido.");
        }
        cupom.validar();
        if (!cupom.getIdRestaurante().equals(getId())) {
            throw new ValidacaoException("O cupom deve ser criado para este restaurante.");
        }
        if (cupom.getValidade().isBefore(LocalDate.now())) { // não faz sentido criar um cupom que já venceu
            throw new ValidacaoException("A data de validade do cupom ja passou.");
        }
        for (Cupom existente : cupons) {
            if (existente.getCodigo().equalsIgnoreCase(cupom.getCodigo())) {
                throw new ValidacaoException("Ja existe um cupom com o codigo " + cupom.getCodigo() + ".");
            }
        }
        cupons.add(cupom);
    }

    // Procura um cupom pelo código que o Cliente digitou (sem diferenciar maiúsculas e minúsculas).
    public Cupom buscarCupom(String codigo) throws ValidacaoException {
        for (Cupom cupom : cupons) {
            if (cupom.getCodigo().equalsIgnoreCase(codigo)) {
                return cupom;
            }
        }
        throw new ValidacaoException("Cupom nao encontrado.");
    }

    public List<Cupom> getCupons() {
        return new ArrayList<>(cupons);
    }

    // Recebe o proprio Pedido junto com a avaliacao, porque so com o id do pedido (que fica dentro
    // da Avaliacao) nao da pra saber se ele ja foi entregue. Assim a regra fica aqui no modelo
    // e vale para qualquer parte do programa, nao so para a tela do cliente.
    public void adicionarAvaliacao(Pedido pedido, Avaliacao novaAvaliacao) throws ValidacaoException{
        if(pedido == null || novaAvaliacao == null){
            throw new ValidacaoException("Avaliacao invalida.");
        }
        novaAvaliacao.validar();
        if(tipoDeUsuario().equals(novaAvaliacao.getTipoAvaliado()) == false){ //lança exceção quando o tipo da avaliação não é o mesmo do tipo do que está sendo avaliado
            throw new ValidacaoException("Avaliador possui tipo distinto da tentativa de avaliacao.");
        }
        if(pedido.getRestaurante() == null || pedido.getRestaurante().getId().equals(getId()) == false){ // o pedido precisa ser deste restaurante
            throw new ValidacaoException("Esse pedido nao e deste restaurante.");
        }
        if(pedido.getID().equals(novaAvaliacao.getIdPedidoAvaliado()) == false){
            throw new ValidacaoException("A avaliacao nao corresponde a esse pedido.");
        }
        if(pedido.isEntregue() == false){ // regra do enunciado: so avalia depois da entrega
            throw new ValidacaoException("So e possivel avaliar depois que o pedido for entregue.");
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
        return TIPO_RESTAURANTE;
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
        return String.format("%s (%.1f)", getNome(), media);
    }
}