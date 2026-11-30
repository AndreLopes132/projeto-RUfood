// Abel Gomes da Silva - 202535040
// André Silva Lopes - 202576022
// Artur Barcelos Damasceno - 202576038
// Lucas Grassano Dias Gonçalves - 202535026

package br.ufjf.rufood;

import java.time.LocalDate;

import br.ufjf.rufood.exceptions.SaldoInsuficienteException;
import br.ufjf.rufood.exceptions.ValidacaoException;
import br.ufjf.rufood.model.Avaliacao;
import br.ufjf.rufood.model.Cliente;
import br.ufjf.rufood.model.Endereco;
import br.ufjf.rufood.model.ItemCardapio;
import br.ufjf.rufood.model.Motoboy;
import br.ufjf.rufood.model.Pedido;
import br.ufjf.rufood.model.Restaurante;
import br.ufjf.rufood.model.Usuario;
import br.ufjf.rufood.model.cupom.CupomPercentual;
import br.ufjf.rufood.model.cupom.CupomValorFixo;
import br.ufjf.rufood.service.RUfoodSistema;

// Demonstração do RUFood no terminal, enquanto a interface gráfica não fica pronta.
// Simula o caminho completo de um pedido, usando a classe central RUfoodSistema,
// e mostra os erros que o sistema barra (tratamento de exceções).
public class DemonstracaoTerminal {

    public static void main(String[] args) {
        try {
            RUfoodSistema sistema = new RUfoodSistema();

            // ===================== 1. CADASTRO DOS USUÁRIOS =====================
            titulo("1. Cadastro de usuarios");

            Restaurante ru = new Restaurante(null, "RU Central", "ru@rufood.com", "123",
                    new Endereco("Campus UFJF", 2, 3), "11.222.333/0001-81", "11h as 14h", 3, "Marmita");
            Cliente cliente = new Cliente(null, "Artur", "artur@email.com", "123",
                    new Endereco("Rua B, 100", 5, 1), "529.982.247-25");
            Motoboy motoboy = new Motoboy(null, "Ze Entregas", "ze@email.com", "123",
                    new Endereco("Rua do Motoboy", 0, 0), "529.982.247-25", 5.0, 10);

            sistema.cadastrarUsuario(ru);
            sistema.cadastrarUsuario(cliente);
            sistema.cadastrarUsuario(motoboy);
            System.out.println("Cadastrados: " + ru.getNome() + " (" + ru.getId() + "), "
                    + cliente.getNome() + " (" + cliente.getId() + "), "
                    + motoboy.getNome() + " (" + motoboy.getId() + ")");

            // dados inválidos são barrados pela validação
            tentar("Cadastrar com e-mail repetido", () -> sistema.cadastrarUsuario(
                    new Cliente(null, "Outro", "artur@email.com", "1", new Endereco("Rua X", 1, 1), "529.982.247-25")));
            tentar("Cadastrar com CPF invalido", () -> sistema.cadastrarUsuario(
                    new Cliente(null, "Maria", "maria@email.com", "1", new Endereco("Rua Y", 1, 1), "111.111.111-11")));

            // ===================== 2. RESTAURANTE MONTA O CARDÁPIO =====================
            titulo("2. Restaurante monta o cardapio e cria cupons");

            ItemCardapio marmita = new ItemCardapio("i1", "Marmita de frango", "Arroz, feijao e frango", 20.0, "Pratos");
            ItemCardapio suco = new ItemCardapio("i2", "Suco de laranja", "Copo de 300 ml", 6.0, "Bebidas");
            ItemCardapio pudim = new ItemCardapio("i3", "Pudim", "Fatia de pudim", 8.0, "Sobremesas");
            marmita.itemEstaDisponivel();
            marmita.itemEhPratoDoDia();
            suco.itemEstaDisponivel();
            // o pudim fica indisponível de propósito
            ru.adicionarItemCardapio(marmita);
            ru.adicionarItemCardapio(suco);
            ru.adicionarItemCardapio(pudim);

            ru.adicionarCupom(new CupomPercentual("QUINZE", ru.getId(), LocalDate.now().plusDays(7), 15));
            ru.adicionarCupom(new CupomValorFixo("DEZOFF", ru.getId(), LocalDate.now().plusDays(7), 10));
            ru.abrirRestaurante();

            System.out.println("Pratos do dia: " + nomes(ru.getPratosDoDia()));
            System.out.println("Itens disponiveis: " + nomes(ru.getItensDisponiveis()));
            System.out.println("Cupons: " + ru.getCupons());

            // ===================== 3. CLIENTE ENTRA E FAZ O PEDIDO =====================
            titulo("3. Cliente faz login, busca e monta o pedido");

            Usuario logado = sistema.fazerLogin("artur@email.com", "123");
            System.out.println("Login: " + logado.getNome() + " (" + logado.tipoDeUsuario() + ")");
            tentar("Login com senha errada", () -> sistema.fazerLogin("artur@email.com", "999"));

            System.out.println("Busca por 'marmita': " + sistema.buscarRestaurantes("marmita").size() + " restaurante(s)");

            Pedido pedido = sistema.criarPedido(cliente, ru);
            pedido.adicionarItem(marmita, 2);
            pedido.adicionarItem(suco, 1);
            tentar("Adicionar item indisponivel (pudim)", () -> pedido.adicionarItem(pudim, 1));
            pedido.aplicarCupom(ru.buscarCupom("quinze"));

            System.out.println();
            System.out.println(pedido.gerarResumo());
            System.out.println();

            // ===================== 4. PAGAMENTO =====================
            titulo("4. Pagamento com o saldo do cliente");

            tentar("Confirmar sem saldo", () -> sistema.confirmarPedido(pedido));
            cliente.adicionarCredito(100.0);
            System.out.printf("Cliente adicionou credito. Saldo: R$ %.2f%n", cliente.getSaldo());
            sistema.confirmarPedido(pedido);
            System.out.printf("Pedido %s confirmado. Saldo agora: R$ %.2f%n", pedido.getID(), cliente.getSaldo());
            System.out.println("Pedidos aguardando o restaurante: " + sistema.getPedidosAguardandoAcao(ru));

            // ===================== 5. RESTAURANTE ACEITA =====================
            titulo("5. Restaurante aceita o pedido");

            pedido.aceitar();
            System.out.println("Situacao: " + pedido.getSituacao());
            tentar("Aceitar o mesmo pedido de novo", () -> pedido.aceitar());

            // ===================== 6. MOTOBOY FAZ A ENTREGA =====================
            titulo("6. Motoboy escolhe e faz a entrega");

            System.out.println("Disponiveis com motoboy indisponivel: " + sistema.getPedidosDisponiveisParaEntrega(motoboy).size());
            motoboy.ficarDisponivel();
            System.out.println("Disponiveis com motoboy disponivel: " + sistema.getPedidosDisponiveisParaEntrega(motoboy));
            sistema.assumirEntrega(motoboy, pedido);
            pedido.iniciarEntrega();
            System.out.println("Situacao: " + pedido.getSituacao() + " | Codigo de entrega do cliente: " + pedido.getCodigoEntrega());
            System.out.println("Pedidos aguardando o cliente: " + sistema.getPedidosAguardandoAcao(cliente));

            tentar("Encerrar com codigo errado", () -> pedido.encerrarEntrega("codigo-errado"));
            pedido.encerrarEntrega(pedido.getCodigoEntrega());
            System.out.println("Situacao: " + pedido.getSituacao());

            // ===================== 7. GORJETA E AVALIAÇÕES =====================
            titulo("7. Cliente da gorjeta e avalia");

            pedido.darGorjeta(5.0);
            System.out.printf("Gorjeta de R$ 5,00 paga. Saldo do cliente: R$ %.2f%n", cliente.getSaldo());

            ru.adicionarAvaliacao(pedido, new Avaliacao("A1", pedido.getID(), cliente.getId(), cliente.getId(),
                    Usuario.TIPO_RESTAURANTE, 5, "Comida otima"));
            motoboy.adicionarAvaliacao(pedido, new Avaliacao("A2", pedido.getID(), cliente.getId(), cliente.getId(),
                    Usuario.TIPO_MOTOBOY, 4, "Chegou rapido"));
            tentar("Avaliar com nota 7", () -> ru.adicionarAvaliacao(pedido, new Avaliacao("A3", pedido.getID(), cliente.getId(),
                    cliente.getId(), Usuario.TIPO_RESTAURANTE, 7, "")));
            System.out.println("Restaurante: " + ru.getNomeComNota() + " | Motoboy: " + motoboy.getNomeComNota());

            // ===================== 8. EXTRATO E LISTA DE PEDIDOS =====================
            titulo("8. Extrato do motoboy e lista de pedidos");

            System.out.println(motoboy.gerarExtrato());
            System.out.println("Pedidos do cliente: " + sistema.getPedidosDoUsuario(cliente));

            // ===================== 9. PEDIDO RECUSADO =====================
            titulo("9. Pedido recusado devolve o dinheiro");

            Pedido segundo = sistema.criarPedido(cliente, ru);
            segundo.adicionarItem(suco, 2);
            sistema.confirmarPedido(segundo);
            System.out.printf("Pedido %s pago. Saldo: R$ %.2f%n", segundo.getID(), cliente.getSaldo());
            tentar("Avaliar um pedido que ainda nao foi entregue", () -> ru.adicionarAvaliacao(segundo,
                    new Avaliacao("A4", segundo.getID(), cliente.getId(), cliente.getId(), Usuario.TIPO_RESTAURANTE, 5, "")));
            segundo.recusar();
            System.out.printf("Restaurante recusou. Saldo devolvido: R$ %.2f%n", cliente.getSaldo());

            titulo("Fim da demonstracao");

        } catch (ValidacaoException | SaldoInsuficienteException e) {
            // só cai aqui se algum passo que deveria dar certo falhar
            System.out.println("Erro inesperado na demonstracao: " + e.getMessage());
        }
    }

    // Uma ação que pode lançar exceção (usada para mostrar os erros que o sistema barra).
    private interface Acao {
        void executar() throws Exception;
    }

    // Executa a ação e mostra se deu certo ou qual erro o sistema devolveu.
    private static void tentar(String descricao, Acao acao) {
        try {
            acao.executar();
            System.out.println("[OK]  " + descricao);
        } catch (Exception e) {
            System.out.println("[BARRADO] " + descricao + " -> " + e.getMessage());
        }
    }

    private static void titulo(String texto) {
        System.out.println();
        System.out.println("===== " + texto + " =====");
    }

    // Monta um texto só com os nomes dos itens, ex.: "Marmita, Suco".
    private static String nomes(java.util.List<ItemCardapio> itens) {
        String texto = "";
        for (ItemCardapio item : itens) {
            if (!texto.isEmpty()) {
                texto += ", ";
            }
            texto += item.getNome();
        }
        return texto;
    }
}