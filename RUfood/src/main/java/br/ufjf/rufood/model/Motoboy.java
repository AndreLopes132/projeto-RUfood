package br.ufjf.rufood.model;

import br.ufjf.rufood.model.enums.TipoDeUsuario;

public class Motoboy extends Usuario {
    public Motoboy(int id, String nome, String email, String senha) {
        super(id, nome, email, senha);
    }

    @Override
    public TipoDeUsuario getTipoDeUsuario() {
        return TipoDeUsuario.MOTOBOY;
    }
}
