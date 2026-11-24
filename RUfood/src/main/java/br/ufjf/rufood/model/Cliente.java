package br.ufjf.rufood.model;
import br.ufjf.rufood.service.ValidadorUtil;
import br.ufjf.rufood.exceptions.ValidacaoException;


public class Cliente extends Usuario {
    private String cpf;
    private double saldo;
    public Cliente(String id, String nome, String email, String senha, Endereco endereco, String cpf) {
        super(id, nome, email, senha, endereco);
        this.cpf = cpf;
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
        return saldo>=valor;
    }
    public void pagar(double valor) throws ValidacaoException{
        //coloquei dois If's pra que dê dois erros diferentes dependendo da exceção que for ativada
        if(valor<=0){
            throw new ValidacaoException("Tentativa de pagar um valor menor ou igual a zero.");
        }
        else if(temSaldo(valor)==false){
            throw new ValidacaoException("O saldo do usuario e insuficiente.");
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
    public void setCpf(String cpf) throws ValidacaoException{
        if(ValidadorUtil.isCpfValido(cpf) == false){
            throw new ValidacaoException("CPF inválido");
        }
        else{
            this.cpf = cpf;
        }
    }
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
