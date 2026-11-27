// Abel Gomes da Silva - 202535040
// André Silva Lopes - 202576022
// Artur Barcelos Damasceno - 202576038
// Lucas Grassano Dias Gonçalves - 202535026

package br.ufjf.rufood.model;
import br.ufjf.rufood.exceptions.SaldoInsuficienteException;
import br.ufjf.rufood.exceptions.ValidacaoException;
import br.ufjf.rufood.service.ValidadorUtil;


public class Cliente extends Usuario {
    private String cpf;
    private double saldo;

    public Cliente() {
        super();
        this.saldo = 0.0;
    }

    public Cliente(String id, String nome, String email, String senha, Endereco endereco, String cpf) {
        super(id, nome, email, senha, endereco);
        this.cpf = cpf;
        this.saldo = 0.0;
    }

    public void adicionarCredito(double valor) throws ValidacaoException{
        if(valor<=0){
            throw new ValidacaoException("Tentativa de adicionar credito com valores menores ou iguais a zero");
        }
        else{
            this.saldo += valor;
        }
    }

    public boolean temSaldo(double valor){
        return this.saldo >= valor;
    }

    public void pagar(double valor) throws ValidacaoException, SaldoInsuficienteException{
        //coloquei dois If's pra que dê dois erros diferentes dependendo da exceção que for ativada
        if(valor<=0){
            throw new ValidacaoException("Tentativa de pagar um valor menor ou igual a zero.");
        }
        else if(temSaldo(valor)==false){
            throw new SaldoInsuficienteException("O saldo é insuficiente. O saldo atual é " + this.saldo);
        }
        else{
            saldo-=valor;
        }
    }
    public void reembolsar(double valor) throws ValidacaoException{
        if(valor<=0){
            throw new ValidacaoException("Valor de reembolso invalido.");
        }
        else{
            saldo+=valor;
        }
    }
    public String getCpf(){
        return cpf;
    }

    public double getSaldo() {
        return saldo;
    }

    //sem setCPF

    @Override
    public void validar() throws ValidacaoException{
        super.validar();
        if(ValidadorUtil.isCpfValido(this.cpf) == false){
            throw new ValidacaoException("CPF inválido");
        }
    }
    @Override
    public String tipoDeUsuario() {
        return tipo_cliente;
    }
}
