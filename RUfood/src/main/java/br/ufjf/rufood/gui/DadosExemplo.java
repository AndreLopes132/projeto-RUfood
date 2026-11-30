// Abel Gomes da Silva - 202535040
// André Silva Lopes - 202576022
// Artur Barcelos Damasceno - 202576038
// Lucas Grassano Dias Gonçalves - 202535026

package br.ufjf.rufood.gui;

import java.time.LocalDate;

import br.ufjf.rufood.exceptions.ValidacaoException;
import br.ufjf.rufood.model.Cliente;
import br.ufjf.rufood.model.Endereco;
import br.ufjf.rufood.model.ItemCardapio;
import br.ufjf.rufood.model.Motoboy;
import br.ufjf.rufood.model.Restaurante;
import br.ufjf.rufood.model.cupom.CupomPercentual;
import br.ufjf.rufood.model.cupom.CupomValorFixo;
import br.ufjf.rufood.service.RUfoodSistema;

// Cria alguns usuarios de exemplo para dar pra testar a interface sem ter que cadastrar tudo.
// Todas as contas usam a senha 123:
// cliente@rufood.com, restaurante@rufood.com, pizzaria@rufood.com e motoboy@rufood.com
public class DadosExemplo {

    public static void carregar(RUfoodSistema sistema) throws ValidacaoException {
        // restaurante aberto, com cardapio e dois cupons
        Restaurante ru = new Restaurante(null, "RU Central", "restaurante@rufood.com", "123",
                new Endereco("Campus UFJF", 2, 3), "11.222.333/0001-81", "11h as 14h", 5, "Marmita");
        sistema.cadastrarUsuario(ru);

        ItemCardapio frango = new ItemCardapio("I1", "Marmita de frango", "Arroz, feijao e frango grelhado", 20.0, "Pratos");
        ItemCardapio vegetariana = new ItemCardapio("I2", "Marmita vegetariana", "Arroz, feijao e legumes", 18.0, "Pratos");
        ItemCardapio suco = new ItemCardapio("I3", "Suco de laranja", "Copo de 300 ml", 6.0, "Bebidas");
        ItemCardapio pudim = new ItemCardapio("I4", "Pudim", "Fatia de pudim de leite", 8.0, "Sobremesas");
        frango.itemEstaDisponivel();
        frango.itemEhPratoDoDia();
        vegetariana.itemEstaDisponivel();
        suco.itemEstaDisponivel();
        // o pudim fica indisponivel de proposito, pra ver que nao da pra pedir
        ru.adicionarItemCardapio(frango);
        ru.adicionarItemCardapio(vegetariana);
        ru.adicionarItemCardapio(suco);
        ru.adicionarItemCardapio(pudim);
        ru.adicionarCupom(new CupomPercentual("QUINZE", ru.getId(), LocalDate.now().plusDays(30), 15));
        ru.adicionarCupom(new CupomValorFixo("DEZOFF", ru.getId(), LocalDate.now().plusDays(30), 10));
        ru.abrirRestaurante();

        // esse comeca fechado
        Restaurante pizzaria = new Restaurante(null, "Pizzaria do Ze", "pizzaria@rufood.com", "123",
                new Endereco("Rua Halfeld, 50", 8, 8), "11.444.777/0001-61", "18h as 23h", 3, "Pizza");
        sistema.cadastrarUsuario(pizzaria);
        ItemCardapio calabresa = new ItemCardapio("I1", "Pizza de calabresa", "Pizza grande, 8 fatias", 45.0, "Pizzas");
        ItemCardapio refrigerante = new ItemCardapio("I2", "Refrigerante 2L", "Garrafa de 2 litros", 12.0, "Bebidas");
        calabresa.itemEstaDisponivel();
        refrigerante.itemEstaDisponivel();
        pizzaria.adicionarItemCardapio(calabresa);
        pizzaria.adicionarItemCardapio(refrigerante);

        Cliente cliente = new Cliente(null, "Artur", "cliente@rufood.com", "123",
                new Endereco("Rua B, 100", 5, 1), "529.982.247-25");
        sistema.cadastrarUsuario(cliente);
        cliente.adicionarCredito(100.0);

        Motoboy motoboy = new Motoboy(null, "Ze Entregas", "motoboy@rufood.com", "123",
                new Endereco("Rua do Motoboy", 0, 0), "111.444.777-35", 5.0, 10);
        sistema.cadastrarUsuario(motoboy);
        motoboy.ficarDisponivel();
    }
}