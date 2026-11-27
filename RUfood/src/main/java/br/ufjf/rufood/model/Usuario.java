// Abel Gomes da Silva - 202535040
// André Silva Lopes - 202576022
// Artur Barcelos Damasceno - 202576038
// Lucas Grassano Dias Gonçalves - 202535026

package br.ufjf.rufood.model;

import br.ufjf.rufood.exceptions.ValidacaoException;
import br.ufjf.rufood.model.interfaces.Identificavel;
import br.ufjf.rufood.model.interfaces.Validavel;
import br.ufjf.rufood.service.ValidadorUtil;

public abstract class Usuario implements Identificavel, Validavel {
    private String id;
    private String nome;
    private String email;
    private String senha;
    private Endereco endereco;
    public static String tipo_cliente = "Cliente";
    public static String tipo_motoboy = "Motoboy";
    public static String tipo_restaurante = "Restaurante";

    public Usuario() {}

    public Usuario(String id, String nome, String email, String senha, Endereco endereco) {
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.senha = senha;
        this.endereco = endereco;
    }

    public abstract String tipoDeUsuario();

    // Metodo para verificar se o email e a senha digitados são autênticos aos credenciais cadastrados pelo usuário.
    public boolean autenticarLogin(String emailInformado, String senhaInformado) {
        if(this.email == null || this.senha == null) {
            return false;
        }
        boolean emailAutenticado = this.email.equals(emailInformado);
        boolean senhaAutenticado = this.senha.equals(senhaInformado);
        return emailAutenticado && senhaAutenticado;
    }

    @Override
    public void validar() throws ValidacaoException {
        ValidadorUtil.validarTextoObrigatorio(nome, "Nome");
        ValidadorUtil.validarTextoObrigatorio(email, "Email");
        ValidadorUtil.validarTextoObrigatorio(senha, "Senha");
        if(endereco == null) {
            throw new ValidacaoException("O endereço deve ser preenchido.");
        }
        endereco.validar();
    }

    @Override
    public String getID() { return id; }
    public String getNome() { return nome; }
    public String getEmail() { return email; }
    public String getSenha() { return senha; }
    public Endereco getEndereco() { return endereco; } 

    public void setID(String novoID) { this.id = novoID; }
    public void setNome(String novoNome) { this.nome = novoNome; }
    public void setEmail(String novoEmail) { this.email = novoEmail; }
    public void setSenha(String novaSenha) { this.senha = novaSenha; }
    public void setEndereco(Endereco novoEndereco) { this.endereco = novoEndereco; }
}
