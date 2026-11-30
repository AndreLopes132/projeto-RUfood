// Abel Gomes da Silva - 202535040
// André Silva Lopes - 202576022
// Artur Barcelos Damasceno - 202576038
// Lucas Grassano Dias Gonçalves - 202535026

package br.ufjf.rufood.persistence;

import br.ufjf.rufood.model.Avaliacao;
import br.ufjf.rufood.model.Pedido;
import br.ufjf.rufood.model.Usuario;

import java.util.ArrayList;
import java.util.List;

// DTO raiz que agrupa todo o estado persistente do sistema em um único arquivo JSON
public class DadosSistema {
    private List<Usuario> usuarios = new ArrayList<>();
    private List<Pedido> pedidos = new ArrayList<>();
    private List<Avaliacao> avaliacoes = new ArrayList<>();
    private int contadorPedidos = 0; // Evita colisão de IDs (P1, P2...) após reiniciar

    public DadosSistema() {}

    public DadosSistema(List<Usuario> usuarios, List<Pedido> pedidos, List<Avaliacao> avaliacoes, int contadorPedidos) {
        this.usuarios = usuarios;
        this.pedidos = pedidos;
        this.avaliacoes = avaliacoes;
        this.contadorPedidos = contadorPedidos;
    }

    public List<Usuario> getUsuarios() { return usuarios; }
    public List<Pedido> getPedidos() { return pedidos; }
    public List<Avaliacao> getAvaliacoes() { return avaliacoes; }
    public int getContadorPedidos() { return contadorPedidos; }
}