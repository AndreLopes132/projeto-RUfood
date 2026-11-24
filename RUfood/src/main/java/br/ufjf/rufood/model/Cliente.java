package br.ufjf.rufood.model;

public class Cliente extends Usuario {
    public Cliente(String id, String nome, String email, String senha, Endereco endereco) {
        super(id, nome, email, senha, endereco);
    }

    @Override
    public String tipoDeUsuario() {
        return tipo_cliente;
    }
}
