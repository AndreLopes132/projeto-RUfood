package br.ufjf.rufood.persistence;

import br.ufjf.rufood.model.Avaliacao;
import br.ufjf.rufood.model.Pedido;
import br.ufjf.rufood.model.Usuario;

import java.util.ArrayList;
import java.util.List;

public class DadosSistema {
    private List<Usuario> usuarios = new ArrayList<>();
    private List<Pedido> pedidos = new ArrayList<>();
    private List<Avaliacao> avaliacoes = new ArrayList<>();

    public DadosSistema() {}

    public DadosSistema(List<Usuario> usuarios, List<Pedido> pedidos, List<Avaliacao> avaliacoes) {
        this.usuarios = usuarios;
        this.pedidos = pedidos;
        this.avaliacoes = avaliacoes;
    }

    public List<Usuario> getUsuarios() { return usuarios; }
    public List<Pedido> getPedidos() { return pedidos; }
    public List<Avaliacao> getAvaliacoes() { return avaliacoes; }
}