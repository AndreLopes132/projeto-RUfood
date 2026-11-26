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
    private List<ItemCardapio> cardapio = new ArrayList<>(); // itens vendidos pelo restaurante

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