// Abel Gomes da Silva - 202535040
// André Silva Lopes - 202576022
// Artur Barcelos Damasceno - 202576038
// Lucas Grassano Dias Gonçalves - 202535026

package br.ufjf.rufood.persistence;

import br.ufjf.rufood.model.Pedido;
import br.ufjf.rufood.model.Usuario;

import java.util.ArrayList;
import java.util.List;

// DTO raiz que agrupa todo o estado persistente do sistema em um único arquivo JSON.
// As avaliações não ficam aqui porque já são salvas dentro de cada Restaurante e Motoboy.
public class DadosSistema {
    private List<Usuario> usuarios = new ArrayList<>();
    private List<Pedido> pedidos = new ArrayList<>();
    private int contadorPedidos = 0;  // Evita colisão de IDs (P1, P2...) após reiniciar
    private int contadorUsuarios = 0; // Mesma ideia para os usuários (U1, U2...), mesmo depois de excluir contas

    public DadosSistema() {}

    public DadosSistema(List<Usuario> usuarios, List<Pedido> pedidos, int contadorPedidos, int contadorUsuarios) {
        this.usuarios = usuarios;
        this.pedidos = pedidos;
        this.contadorPedidos = contadorPedidos;
        this.contadorUsuarios = contadorUsuarios;
    }

    public List<Usuario> getUsuarios() { return usuarios; }
    public List<Pedido> getPedidos() { return pedidos; }
    public int getContadorPedidos() { return contadorPedidos; }
    public int getContadorUsuarios() { return contadorUsuarios; }
}