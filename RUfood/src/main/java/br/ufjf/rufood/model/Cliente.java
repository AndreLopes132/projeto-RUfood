package br.ufjf.rufood.model;

import br.ufjf.rufood.model.enums.TipoDeUsuario;

public class Cliente extends Usuario {
    public Cliente(int id, String nome, String email, String senha) {
        super(id, nome, email, senha);
    }

    @Override
    public TipoDeUsuario getTipoDeUsuario() {
        return TipoDeUsuario.CLIENTE;
    }
}
