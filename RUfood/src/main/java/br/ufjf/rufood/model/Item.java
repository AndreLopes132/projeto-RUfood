// Abel Gomes da Silva - 202535040
// André Silva Lopes - 202576022
// Artur Barcelos Damasceno - 202576038
// Lucas Grassano Dias Gonçalves - 202535026

package br.ufjf.rufood.model;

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
