package br.ufjf.rufood.model;

public class Motoboy extends Usuario {
    public Motoboy(String id, String nome, String email, String senha, Endereco endereco) {
        super(id, nome, email, senha, endereco);
    }

    @Override
    public String tipoDeUsuario() {
        return tipo_motoboy;
    }
}
