// Abel Gomes da Silva - 202535040
// André Silva Lopes - 202576022
// Artur Barcelos Damasceno - 202576038
// Lucas Grassano Dias Gonçalves - 202535026

package br.ufjf.rufood.model;

import br.ufjf.rufood.exceptions.ValidacaoException;
import br.ufjf.rufood.model.interfaces.Validavel;
import br.ufjf.rufood.service.ValidadorUtil;

public class ItemCardapio implements Validavel {
    private final String id;
    private String nome;
    private String descricao;
    private double preco;
    private boolean itemDisponivel;
    private boolean ehPratoDoDia;
    private String secao;

    public ItemCardapio(String id, String nome, String descricao, double preco, String secao){
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
        this.preco = preco;
        this.secao = secao;
    }

    public String getID() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public double getPreco() {
        return preco;
    }

    public boolean isItemDisponivel() {
        return itemDisponivel;
    }

    public boolean isEhPratoDoDia() {
        return ehPratoDoDia;
    }

    public String getSecao() {
        return secao;
    }
    public void itemEstaDisponivel(){
        itemDisponivel = true;
    }
    public void itemNaoEstaDisponivel(){
        itemDisponivel = false;
    }
    public void setNome(String nome) throws ValidacaoException {
        validarNome(nome);
        this.nome = nome;
    }
    public void setDescricao(String descricao) throws ValidacaoException {
        ValidadorUtil.validarTextoObrigatorio(descricao, "Descricao do item no cardapio");
        this.descricao = descricao;
    }
    public void setPreco(double valor) throws ValidacaoException{
        if(valor<=0){
            throw new ValidacaoException("Preco do item no cardapio invalido.");
        }
        else{
            this.preco = valor;
        }
    }
    public void setSecao(String secao) throws ValidacaoException {
        ValidadorUtil.validarTextoObrigatorio(secao, "Secao do item no cardapio");
        this.secao = secao;
    }
    public void itemEhPratoDoDia(){
        ehPratoDoDia = true;
    }
    public void itemNaoEhPratoDoDia(){
        ehPratoDoDia = false;
    }

    // Mesma regra do nome dos usuarios: obrigatorio e com mais de um caractere.
    private static void validarNome(String nome) throws ValidacaoException {
        ValidadorUtil.validarTextoObrigatorio(nome, "Nome do item no cardapio");
        if (nome.trim().length() <= 1) {
            throw new ValidacaoException("O nome do item deve possuir mais de um caractere.");
        }
    }

    @Override
    public void validar() throws ValidacaoException {
        validarNome(this.nome);
        ValidadorUtil.validarTextoObrigatorio(descricao, "Descricao do item no cardapio");
        ValidadorUtil.validarTextoObrigatorio(this.secao, "Secao do item no cardapio");
        if(preco <=0){
            throw new ValidacaoException("Preco do item no cardapio invalido.");
        }

    }
}