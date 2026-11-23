package br.ufjf.rufood.model;

import br.ufjf.rufood.model.enums.TipoDeUsuario;

public abstract class Usuario {
    protected int id;
    protected String nome;
    protected String email;
    protected String senha;

    public Usuario(int id, String nome, String email, String senha) {
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.senha = senha;
    }

    public abstract TipoDeUsuario getTipoDeUsuario();

    public int getID() { return id; }
    public String getNome() { return nome; }
    public String getEmail() { return email; }
    public String getSenha() { return senha; }

    public void setID(int novoID) { this.id = novoID; }
    public void setNome(String novoNome) { this.nome = novoNome; }
    public void setEmail(String novoEmail) { this.email = novoEmail; }
    public void setSenha(String novaSenha) { this.senha = novaSenha; }
}
