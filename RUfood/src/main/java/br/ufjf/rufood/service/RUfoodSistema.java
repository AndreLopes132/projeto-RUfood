// Abel Gomes da Silva - 202535040
// André Silva Lopes - 202576022
// Artur Barcelos Damasceno - 202576038
// Lucas Grassano Dias Gonçalves - 202535026

package br.ufjf.rufood.service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import br.ufjf.rufood.exceptions.SaldoInsuficienteException;
import br.ufjf.rufood.exceptions.ValidacaoException;
import br.ufjf.rufood.model.Cliente;
import br.ufjf.rufood.model.Endereco;
import br.ufjf.rufood.model.Motoboy;
import br.ufjf.rufood.model.Pedido;
import br.ufjf.rufood.model.Restaurante;
import br.ufjf.rufood.model.Usuario;
import br.ufjf.rufood.persistence.DadosSistema;
import br.ufjf.rufood.persistence.PersistenciaJson;

// Classe central do RUFood: guarda todos os usuários e pedidos do sistema e faz as operações
// que envolvem mais de um objeto (cadastro, login, busca de restaurantes, pedidos...).
// A interface gráfica e a leitura/escrita em arquivos vão usar esta classe.
public class RUfoodSistema {

    private List<Usuario> usuarios = new ArrayList<>();
    private List<Pedido> pedidos = new ArrayList<>(); // só pedidos já confirmados (pagos)
    private int contadorPedidos = 0; // usado para gerar o id dos pedidos: P1, P2, P3...
    private int contadorUsuarios = 0; // usado para gerar o id dos usuários: U1, U2, U3... (nunca volta)
    private final PersistenciaJson persistencia = new PersistenciaJson();

    // ===================== USUÁRIOS =====================

    // Cadastra um Cliente, Restaurante ou Motoboy (polimorfismo: todos são Usuario).
    // Valida os dados, não deixa repetir e-mail e gera um id novo para o usuário.
    public void cadastrarUsuario(Usuario usuario) throws ValidacaoException {
        if (usuario == null) {
            throw new ValidacaoException("Usuario invalido.");
        }
        usuario.validar(); // cada tipo de usuário valida do seu jeito (CPF, CNPJ, frete...)

        for (Usuario existente : usuarios) {
            if (existente.getEmail().equalsIgnoreCase(usuario.getEmail().trim())) {
                throw new ValidacaoException("Ja existe um usuario com o e-mail " + usuario.getEmail() + ".");
            }
            // dois usuários do MESMO tipo não podem ter o mesmo CPF/CNPJ
            // (a mesma pessoa pode ter uma conta de Cliente e outra de Motoboy)
            if (existente.getClass() == usuario.getClass()
                    && documentoDe(existente).equals(documentoDe(usuario))) {
                throw new ValidacaoException("Ja existe um " + usuario.tipoDeUsuario() + " com esse CPF/CNPJ.");
            }
        }

        usuario.setID(gerarIdUsuario());
        usuarios.add(usuario);
    }

    // Devolve só os números do CPF (Cliente e Motoboy) ou do CNPJ (Restaurante),
    // assim "529.982.247-25" e "52998224725" contam como o mesmo documento.
    private String documentoDe(Usuario usuario) {
        String documento = "";
        if (usuario instanceof Cliente) {
            documento = ((Cliente) usuario).getCpf();
        } else if (usuario instanceof Motoboy) {
            documento = ((Motoboy) usuario).getCpf();
        } else if (usuario instanceof Restaurante) {
            documento = ((Restaurante) usuario).getCnpj();
        }
        return documento.replaceAll("\\D", "");
    }

    // Gera um id novo: U1, U2, U3...
    // Usa um contador que só aumenta (e é salvo no arquivo). Assim o id de uma conta excluída
    // nunca é dado para outra pessoa, que passaria a "herdar" os pedidos antigos dela.
    private String gerarIdUsuario() {
        do {
            contadorUsuarios++;
        } while (existeUsuarioComId("U" + contadorUsuarios));
        return "U" + contadorUsuarios;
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
    // Não deixa remover quem ainda tem pedido em andamento, para nenhum pedido ficar "órfão".
    public void removerUsuario(String id) throws ValidacaoException {
        Usuario usuario = buscarUsuario(id);
        for (Pedido pedido : pedidos) {
            if (pertenceAoUsuario(pedido, usuario) && pedido.isEmAndamento()) {
                throw new ValidacaoException("Nao e possivel remover a conta com pedidos em andamento.");
            }
        }
        usuarios.remove(usuario);
    }

    // Edita os dados que todo usuário tem (nome, e-mail, senha e endereço).
    // Confere tudo antes de mudar, assim se algum dado estiver errado nada é alterado.
    public void editarUsuario(Usuario usuario, String nome, String email, String senha, Endereco endereco)
            throws ValidacaoException {
        if (usuario == null) {
            throw new ValidacaoException("Usuario invalido.");
        }
        ValidadorUtil.validarTextoObrigatorio(nome, "Nome");
        if (nome.trim().length() <= 1) {
            throw new ValidacaoException("O nome deve possuir mais de um caractere.");
        }
        ValidadorUtil.validarEmail(email);
        ValidadorUtil.validarTextoObrigatorio(senha, "Senha");
        if (endereco == null) {
            throw new ValidacaoException("O endereço deve ser preenchido.");
        }
        endereco.validar();

        // não pode usar um e-mail que já é de outra pessoa
        for (Usuario outro : usuarios) {
            if (outro != usuario && outro.getEmail().equalsIgnoreCase(email.trim())) {
                throw new ValidacaoException("Ja existe um usuario com o e-mail " + email.trim() + ".");
            }
        }

        usuario.setNome(nome.trim());
        usuario.setEmail(email.trim());
        usuario.setSenha(senha);
        usuario.setEndereco(endereco);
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

    // Quantos pedidos do restaurante ainda não foram entregues (nem recusados).
    public int contarPedidosEmAndamento(Restaurante restaurante) {
        int total = 0;
        for (Pedido pedido : pedidos) {
            if (pedido.getRestaurante().getId().equals(restaurante.getId()) && pedido.isEmAndamento()) {
                total++;
            }
        }
        return total;
    }

    // O restaurante só recebe pedidos se estiver aberto e abaixo do limite de pedidos em andamento.
    // Usa o aceitaNovosPedidos do Restaurante (feito pelo Abel).
    public boolean podeReceberPedidos(Restaurante restaurante) {
        return restaurante.aceitaNovosPedidos(contarPedidosEmAndamento(restaurante));
    }

    // ===================== PEDIDOS =====================

    // Cria um pedido novo (ainda não pago) do Cliente para o Restaurante.
    // A retirada é no endereço do restaurante e a entrega no endereço do cliente.
    // O pedido só entra na lista do sistema quando for confirmado (confirmarPedido).
    public Pedido criarPedido(Cliente cliente, Restaurante restaurante) throws ValidacaoException {
        if (cliente == null || restaurante == null) {
            throw new ValidacaoException("Cliente e restaurante sao obrigatorios.");
        }
        if (!podeReceberPedidos(restaurante)) {
            throw new ValidacaoException("O restaurante esta fechado ou atingiu o limite de pedidos.");
        }
        contadorPedidos++;
        String id = "P" + contadorPedidos;
        return new Pedido(id, cliente, restaurante, restaurante.getEndereco(), cliente.getEndereco());
    }

    // Confirma o pedido: o Cliente paga (Pedido.confirmar) e o pedido entra na lista do sistema.
    // Confere de novo o limite do restaurante, porque ele pode ter mudado enquanto o cliente montava o pedido.
    public void confirmarPedido(Pedido pedido) throws ValidacaoException, SaldoInsuficienteException {
        if (pedido == null) {
            throw new ValidacaoException("Pedido invalido.");
        }
        if (pedidos.contains(pedido)) {
            throw new ValidacaoException("Este pedido ja foi confirmado.");
        }
        if (!podeReceberPedidos(pedido.getRestaurante())) {
            throw new ValidacaoException("O restaurante esta fechado ou atingiu o limite de pedidos.");
        }
        pedido.confirmar(); // se faltar saldo, lança exceção e o pedido não entra na lista
        pedidos.add(pedido);
    }

    // Procura um pedido pelo id. Se não achar, lança exceção.
    public Pedido buscarPedido(String id) throws ValidacaoException {
        for (Pedido pedido : pedidos) {
            if (pedido.getID().equals(id)) {
                return pedido;
            }
        }
        throw new ValidacaoException("Pedido nao encontrado.");
    }

    // Lista de pedidos do usuário: os que realizou (Cliente), recebeu (Restaurante) ou entregou (Motoboy).
    // Os que aguardam uma ação dele aparecem primeiro, como pede o enunciado.
    public List<Pedido> getPedidosDoUsuario(Usuario usuario) {
        List<Pedido> aguardando = new ArrayList<>();
        List<Pedido> outros = new ArrayList<>();
        for (Pedido pedido : pedidos) {
            if (pertenceAoUsuario(pedido, usuario)) {
                if (aguardaAcaoDoUsuario(pedido, usuario)) {
                    aguardando.add(pedido);
                } else {
                    outros.add(pedido);
                }
            }
        }
        aguardando.addAll(outros); // junta: primeiro os que aguardam ação, depois o resto
        return aguardando;
    }

    // Só os pedidos que esperam uma ação do usuário (o que ele vê primeiro ao entrar).
    public List<Pedido> getPedidosAguardandoAcao(Usuario usuario) {
        List<Pedido> resultado = new ArrayList<>();
        for (Pedido pedido : pedidos) {
            if (pertenceAoUsuario(pedido, usuario) && aguardaAcaoDoUsuario(pedido, usuario)) {
                resultado.add(pedido);
            }
        }
        return resultado;
    }

    // O pedido é deste usuário? (como cliente, restaurante ou motoboy)
    private boolean pertenceAoUsuario(Pedido pedido, Usuario usuario) {
        String id = usuario.getId();
        if (pedido.getCliente().getId().equals(id)) {
            return true;
        }
        if (pedido.getRestaurante().getId().equals(id)) {
            return true;
        }
        return pedido.getMotoboy() != null && pedido.getMotoboy().getId().equals(id);
    }

    // O que cada tipo de usuário precisa fazer:
    // Restaurante -> aceitar ou recusar; Motoboy -> sair para entrega ou encerrar;
    // Cliente -> informar o código de entrega ao motoboy.
    private boolean aguardaAcaoDoUsuario(Pedido pedido, Usuario usuario) {
        if (usuario instanceof Restaurante) {
            return pedido.isAguardandoAceite();
        }
        if (usuario instanceof Motoboy) {
            return pedido.isEmPreparo() || pedido.isEmEntrega();
        }
        if (usuario instanceof Cliente) {
            return pedido.isEmEntrega();
        }
        return false;
    }

    // ===================== ENTREGAS =====================

    // Pedidos que o Motoboy pode escolher: aceitos pelo restaurante, ainda sem entregador
    // e compatíveis com as preferências dele (frete mínimo e volume máximo).
    public List<Pedido> getPedidosDisponiveisParaEntrega(Motoboy motoboy) {
        List<Pedido> resultado = new ArrayList<>();
        for (Pedido pedido : pedidos) {
            if (pedido.isDisponivelParaEntrega() && motoboy.aceitaPedido(pedido.getFrete(), pedido.getVolume())) {
                resultado.add(pedido);
            }
        }
        return resultado;
    }

    // O Motoboy assume a entrega de um pedido.
    // O Pedido.atribuirMotoboy já impede que dois motoboys peguem o mesmo pedido.
    public void assumirEntrega(Motoboy motoboy, Pedido pedido) throws ValidacaoException {
        if (motoboy == null || pedido == null) {
            throw new ValidacaoException("Motoboy e pedido sao obrigatorios.");
        }
        if (!motoboy.aceitaPedido(pedido.getFrete(), pedido.getVolume())) {
            throw new ValidacaoException("Voce esta indisponivel ou o pedido nao combina com suas preferencias.");
        }
        pedido.atribuirMotoboy(motoboy);
    }

    // Devolve uma cópia da lista de pedidos.
    public List<Pedido> getPedidos() {
        return new ArrayList<>(pedidos);
    }

    // ===================== PERSISTÊNCIA EM ARQUIVO =====================

    public boolean temArquivoSalvo() {
        return persistencia.arquivoExiste();
    }

    public void salvarDados() throws IOException {
        DadosSistema dados = new DadosSistema(usuarios, pedidos, contadorPedidos, contadorUsuarios);
        persistencia.salvar(dados);
    }

    public void carregarDados() throws IOException {
        DadosSistema dados = persistencia.carregar();
        this.usuarios = (dados.getUsuarios() != null) ? dados.getUsuarios() : new ArrayList<>();
        this.pedidos = (dados.getPedidos() != null) ? dados.getPedidos() : new ArrayList<>();
        this.contadorPedidos = dados.getContadorPedidos();
        this.contadorUsuarios = dados.getContadorUsuarios();

        // Arquivos salvos antes de existir o contador de usuários vêm com 0:
        // nesse caso o contador começa a partir do maior id que já existe.
        for (Usuario usuario : this.usuarios) {
            contadorUsuarios = Math.max(contadorUsuarios, numeroDoId(usuario.getId(), "U"));
        }

        // Religar referências: evita que o pedido aponte para uma cópia separada do usuário
        for (Pedido pedido : this.pedidos) {
            Cliente clienteReal = (Cliente) buscarUsuarioPorIdOuNull(pedido.getCliente().getId());
            Restaurante restauranteReal = (Restaurante) buscarUsuarioPorIdOuNull(pedido.getRestaurante().getId());
            Motoboy motoboyReal = (pedido.getMotoboy() != null)
                    ? (Motoboy) buscarUsuarioPorIdOuNull(pedido.getMotoboy().getId())
                    : null;

            pedido.religarUsuarios(clienteReal, restauranteReal, motoboyReal);

            // Garante que os contadores sejam pelo menos o maior número já usado
            // (inclusive ids de contas que já foram excluídas, mas ainda aparecem nos pedidos)
            contadorPedidos = Math.max(contadorPedidos, numeroDoId(pedido.getID(), "P"));
            contadorUsuarios = Math.max(contadorUsuarios, numeroDoId(pedido.getCliente().getId(), "U"));
            contadorUsuarios = Math.max(contadorUsuarios, numeroDoId(pedido.getRestaurante().getId(), "U"));
            if (pedido.getMotoboy() != null) {
                contadorUsuarios = Math.max(contadorUsuarios, numeroDoId(pedido.getMotoboy().getId(), "U"));
            }
        }
    }

    private Usuario buscarUsuarioPorIdOuNull(String id) {
        for (Usuario u : usuarios) {
            if (u.getId().equals(id)) {
                return u;
            }
        }
        return null;
    }

    // Tira o número de um id, ex.: "P12" -> 12 e "U3" -> 3. Se o id estiver fora desse formato, devolve 0.
    private int numeroDoId(String id, String prefixo) {
        if (id == null || !id.startsWith(prefixo)) {
            return 0;
        }
        try {
            return Integer.parseInt(id.substring(prefixo.length()));
        } catch (NumberFormatException e) {
            return 0;
        }
    }


}