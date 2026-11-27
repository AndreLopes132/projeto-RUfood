// Abel Gomes da Silva - 202535040
// André Silva Lopes - 202576022
// Artur Barcelos Damasceno - 202576038
// Lucas Grassano Dias Gonçalves - 202535026

package br.ufjf.rufood.model;

import java.time.LocalDateTime;

import br.ufjf.rufood.exceptions.ValidacaoException;

// Registro de uma entrega já feita por um Motoboy.
// Guarda só os dados que o extrato precisa (e não o Pedido inteiro),
// assim o Motoboy não fica apontando para o Pedido que aponta de volta para ele.
public class Entrega {
    private String idPedido;
    private String enderecoEntrega;
    private int distanciaKm;
    private double frete;
    private double gorjeta;
    private LocalDateTime dataEntrega;

    public Entrega(String idPedido, String enderecoEntrega, int distanciaKm, double frete, LocalDateTime dataEntrega) {
        this.idPedido = idPedido;
        this.enderecoEntrega = enderecoEntrega;
        this.distanciaKm = distanciaKm;
        this.frete = frete;
        this.gorjeta = 0.0;
        this.dataEntrega = dataEntrega;
    }

    // A gorjeta chega depois da entrega, quando o Cliente decide dar.
    public void adicionarGorjeta(double valor) throws ValidacaoException {
        if (valor <= 0) {
            throw new ValidacaoException("O valor da gorjeta deve ser positivo.");
        }
        if (gorjeta > 0) {
            throw new ValidacaoException("A gorjeta desta entrega já foi registrada.");
        }
        this.gorjeta = valor;
    }

    // Quanto o Motoboy ganhou nesta entrega.
    public double getGanho() {
        return frete + gorjeta;
    }

    public String getIdPedido()           { return idPedido; }
    public String getEnderecoEntrega()    { return enderecoEntrega; }
    public int getDistanciaKm()           { return distanciaKm; }
    public double getFrete()              { return frete; }
    public double getGorjeta()            { return gorjeta; }
    public LocalDateTime getDataEntrega() { return dataEntrega; }

    @Override
    public String toString() {
        return String.format("Pedido #%s | %s | %d km | Frete R$ %.2f | Gorjeta R$ %.2f | Total R$ %.2f",
                idPedido, enderecoEntrega, distanciaKm, frete, gorjeta, getGanho());
    }
}