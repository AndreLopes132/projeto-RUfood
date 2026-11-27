// Abel Gomes da Silva - 202535040
// André Silva Lopes - 202576022
// Artur Barcelos Damasceno - 202576038
// Lucas Grassano Dias Gonçalves - 202535026

package br.ufjf.rufood.service;

import java.util.ArrayList;
import java.util.List;

import br.ufjf.rufood.exceptions.ValidacaoException;
import br.ufjf.rufood.model.Restaurante;
import br.ufjf.rufood.model.Usuario;

// Classe central do RUFood: guarda todos os usuários do sistema e faz as operações
// que envolvem mais de um objeto (cadastro, login, busca de restaurantes...).
// A interface gráfica e a leitura/escrita em arquivos vão usar esta classe.
public class RUfoodSistema {

    private List<Usuario> usuarios = new ArrayList<>();

    // ===================== USUÁRIOS =====================

    // Cadastra um Cliente, Restaurante ou Motoboy (polimorfismo: todos são Usuario).
    // Valida os dados, não deixa repetir e-mail e gera um id novo para o usuário.
    public void cadastrarUsuario(Usuario usuario) throws ValidacaoException {
        if (usuario == null) {
            throw new ValidacaoException("Usuario invalido.");
        }
        usuario.validar(); // cada tipo de usuário valida do seu jeito (CPF, CNPJ, frete...)

        for (Usuario existente : usuarios) {
            if (existente.getEmail().equalsIgnoreCase(usuario.getEmail())) {
                throw new ValidacaoException("Ja existe um usuario com o e-mail " + usuario.getEmail() + ".");
            }
        }

        usuario.setID(gerarIdUsuario());
        usuarios.add(usuario);
    }

    // Gera um id que ainda não existe: U1, U2, U3...
    private String gerarIdUsuario() {
        int numero = usuarios.size() + 1;
        while (existeUsuarioComId("U" + numero)) {
            numero++;
        }
        return "U" + numero;
    }

    private boolean existeUsuarioComId(String id) {
        for (Usuario usuario : usuarios) {
            if (usuario.getId().equals(id)) {
                return true;
            }
        }
        return false;
    }

    // Procura um usuário pelo id. Se não achar, lança exceção.
    public Usuario buscarUsuario(String id) throws ValidacaoException {
        for (Usuario usuario : usuarios) {
            if (usuario.getId().equals(id)) {
                return usuario;
            }
        }
        throw new ValidacaoException("Usuario nao encontrado.");
    }

    // Remove a conta de um usuário.
    public void removerUsuario(String id) throws ValidacaoException {
        Usuario usuario = buscarUsuario(id);
        usuarios.remove(usuario);
    }

    // Login: procura o usuário com esse e-mail e senha.
    // Usa o autenticarLogin do Usuario (feito pelo Lucas).
    public Usuario fazerLogin(String email, String senha) throws ValidacaoException {
        for (Usuario usuario : usuarios) {
            if (usuario.autenticarLogin(email, senha)) {
                return usuario;
            }
        }
        throw new ValidacaoException("E-mail ou senha incorretos.");
    }

    // Devolve uma cópia da lista, para ninguém de fora mexer nos usuários sem passar pelos métodos acima.
    public List<Usuario> getUsuarios() {
        return new ArrayList<>(usuarios);
    }

    // ===================== BUSCA DE RESTAURANTES =====================

    // Devolve todos os restaurantes cadastrados.
    // instanceof verifica se o Usuario é, na verdade, um Restaurante.
    public List<Restaurante> getRestaurantes() {
        List<Restaurante> restaurantes = new ArrayList<>();
        for (Usuario usuario : usuarios) {
            if (usuario instanceof Restaurante) {
                restaurantes.add((Restaurante) usuario);
            }
        }
        return restaurantes;
    }

    // Busca restaurantes pelo nome ou pelo tipo de comida (sem diferenciar maiúsculas e minúsculas).
    // Ex.: "pizza" acha "Pizzaria do Zé" (nome) e restaurantes com tipo "Pizza".
    public List<Restaurante> buscarRestaurantes(String texto) {
        List<Restaurante> resultado = new ArrayList<>();
        String busca = (texto == null) ? "" : texto.trim().toLowerCase();
        for (Restaurante restaurante : getRestaurantes()) {
            boolean nomeCombina = restaurante.getNome().toLowerCase().contains(busca);
            boolean tipoCombina = restaurante.getTipoComida().toLowerCase().contains(busca);
            if (nomeCombina || tipoCombina) {
                resultado.add(restaurante);
            }
        }
        return resultado;
    }
}