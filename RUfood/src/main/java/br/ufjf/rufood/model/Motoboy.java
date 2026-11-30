// Abel Gomes da Silva - 202535040
// André Silva Lopes - 202576022
// Artur Barcelos Damasceno - 202576038
// Lucas Grassano Dias Gonçalves - 202535026

package br.ufjf.rufood.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import br.ufjf.rufood.exceptions.ValidacaoException;
import br.ufjf.rufood.model.interfaces.Avaliavel;
import br.ufjf.rufood.service.ValidadorUtil;

public class Motoboy extends Usuario implements Avaliavel {
    private String cpf;
    private boolean disponivelPraEntrega = false;
    private double freteMinimo;
    private int volumeMaximoDaBag;
    private List<Avaliacao> avaliacoes = new ArrayList<>();
    private List<Entrega> entregas = new ArrayList<>(); // entregas já realizadas, usadas no extrato

    public Motoboy() {
        super();
    }

    public Motoboy(String id, String nome, String email, String senha, Endereco endereco, String cpf, double freteMinimo, int volumeMaximoDaBag) {
        super(id, nome, email, senha, endereco);
        this.cpf = cpf;
        this.freteMinimo = freteMinimo;
        this.volumeMaximoDaBag = volumeMaximoDaBag;
    }
    public void ficarDisponivel(){ disponivelPraEntrega = true;}
    public void ficarIndisponivel(){ disponivelPraEntrega = false;}

    public String getCpf() {
        return cpf;
    }

    public boolean isDisponivelPraEntrega() {
        return disponivelPraEntrega;
    }

    public double getFreteMinimo() {
        return freteMinimo;
    }

    public int getVolumeMaximoDaBag() {
        return volumeMaximoDaBag;
    }
    public void setFreteMinimo(double valor) throws ValidacaoException{
        if(valor<0){
            throw new ValidacaoException("Valor do frete invalido");
        }
        else{
            freteMinimo = valor;
        }
    }
    public void setVolumeMaximoDaBag(int volume) throws ValidacaoException{
        if(volume<=0){
            throw new ValidacaoException("Volume maximo da mochila invalido.");
        }
        else{
            volumeMaximoDaBag = volume;
        }
    }
    public boolean aceitaPedido(double frete, int volume){
        return disponivelPraEntrega && frete >= freteMinimo && volume <= volumeMaximoDaBag;
    }
    // Recebe o proprio Pedido junto com a avaliacao, porque so com o id do pedido (que fica dentro
    // da Avaliacao) nao da pra saber se ele ja foi entregue. Assim a regra fica aqui no modelo
    // e vale para qualquer parte do programa, nao so para a tela do cliente.
    public void adicionarAvaliacao(Pedido pedido, Avaliacao novaAvaliacao) throws ValidacaoException{
        if(pedido == null || novaAvaliacao == null){
            throw new ValidacaoException("Avaliacao invalida.");
        }
        novaAvaliacao.validar();
        if(tipoDeUsuario().equals(novaAvaliacao.getTipoAvaliado()) == false){ //lança exceção quando o tipo da avaliação não é o mesmo do tipo do que está sendo avaliado
            throw new ValidacaoException("Avaliador possui tipo distinto da tentativa de avaliacao.");
        }
        if(pedido.getMotoboy() == null || pedido.getMotoboy().getId().equals(getId()) == false){ // o pedido precisa ser deste motoboy
            throw new ValidacaoException("Esse pedido nao e deste motoboy.");
        }
        if(pedido.getID().equals(novaAvaliacao.getIdPedidoAvaliado()) == false){
            throw new ValidacaoException("A avaliacao nao corresponde a esse pedido.");
        }
        if(pedido.isEntregue() == false){ // regra do enunciado: so avalia depois da entrega
            throw new ValidacaoException("So e possivel avaliar depois que o pedido for entregue.");
        }
        for(Avaliacao avaliacoesJaFeitas : avaliacoes){
            if(avaliacoesJaFeitas.getIdPedidoAvaliado().equals(novaAvaliacao.getIdPedidoAvaliado())){
                throw new ValidacaoException("Tentativa de avaliar o mesmo pedido duas vezes");
            }
        }
        avaliacoes.add(novaAvaliacao);
    }

    public List<Avaliacao> getAvaliacoes(){
        return new ArrayList<>(avaliacoes);
    }

    public void assumirEntrega(Pedido pedido) throws ValidacaoException {
        if (pedido == null) {
            throw new ValidacaoException("Pedido inválido.");
        }
        if (!aceitaPedido(pedido.getFrete(), pedido.getVolume())) {
            throw new ValidacaoException("Motoboy indisponível ou pedido incompatível com as preferências.");
        }
        pedido.atribuirMotoboy(this);
    }

    private void validarPedidoDoMotoboy(Pedido pedido) throws ValidacaoException {
        if (pedido == null || pedido.getMotoboy() == null
                || !pedido.getMotoboy().getId().equals(this.getId())) {
            throw new ValidacaoException("Este pedido não está atribuído a este motoboy.");
        }
    }

    public void iniciarEntrega(Pedido pedido) throws ValidacaoException {
        validarPedidoDoMotoboy(pedido);
        pedido.iniciarEntrega();
    }

    public void encerrarEntrega(Pedido pedido, String codigoEntrega) throws ValidacaoException {
        validarPedidoDoMotoboy(pedido);
        pedido.encerrarEntrega(codigoEntrega);
    }

    public List<Pedido> listarEntregasPorDia(List<Pedido> todosOsPedidos, LocalDate data) throws ValidacaoException {
        if (data == null) {
            throw new ValidacaoException("Data inválida.");
        }
        List<Pedido> entregasDoDia = new ArrayList<>();
        if (todosOsPedidos == null) {
            return entregasDoDia;
        }
        for (Pedido p : todosOsPedidos) {
            if (p.isEntregue()
                    && p.getMotoboy() != null
                    && p.getMotoboy().getId().equals(this.getId())
                    && p.getDataEntrega() != null
                    && p.getDataEntrega().toLocalDate().equals(data)) {
                entregasDoDia.add(p);
            }
        }
        return entregasDoDia;
    }

    // ===================== ENTREGAS =====================

    // Guarda uma entrega que acabou de ser encerrada.
    // É chamado pelo Pedido no momento em que o Motoboy informa o código de entrega correto.
    public void registrarEntrega(Entrega entrega) throws ValidacaoException {
        if (entrega == null) {
            throw new ValidacaoException("Entrega invalida.");
        }
        for (Entrega existente : entregas) {
            if (existente.getIdPedido().equals(entrega.getIdPedido())) {
                throw new ValidacaoException("A entrega do pedido " + entrega.getIdPedido() + " ja foi registrada.");
            }
        }
        entregas.add(entrega);
    }

    // Registra a gorjeta que o Cliente deu depois da entrega.
    public void registrarGorjeta(String idPedido, double valor) throws ValidacaoException {
        Entrega entrega = buscarEntrega(idPedido);
        entrega.adicionarGorjeta(valor);
    }

    // Procura uma entrega pelo id do pedido. Se não achar, lança exceção.
    public Entrega buscarEntrega(String idPedido) throws ValidacaoException {
        for (Entrega entrega : entregas) {
            if (entrega.getIdPedido().equals(idPedido)) {
                return entrega;
            }
        }
        throw new ValidacaoException("Entrega nao encontrada.");
    }

    // Devolve uma cópia da lista, para ninguém de fora alterar o histórico de entregas.
    public List<Entrega> getEntregas() {
        return new ArrayList<>(entregas);
    }
    // ===================== EXTRATO =====================

    // Soma frete + gorjeta de todas as entregas feitas em um dia.
    public double calcularGanhoDoDia(LocalDate dia) {
        double soma = 0;
        for (Entrega entrega : entregas) {
            if (entrega.getDataEntrega().toLocalDate().equals(dia)) {
                soma += entrega.getGanho();
            }
        }
        return soma;
    }

    // Soma frete + gorjeta de todas as entregas já feitas.
    public double calcularGanhoTotal() {
        double soma = 0;
        for (Entrega entrega : entregas) {
            soma += entrega.getGanho();
        }
        return soma;
    }

    // Monta o extrato que o Motoboy consulta: uma linha por entrega,
    // com o frete e a gorjeta de cada uma, e no final o ganho do dia e o total.
    public String gerarExtrato() {
        DateTimeFormatter formatoDataHora = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        DateTimeFormatter formatoData = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        LocalDate hoje = LocalDate.now();

        String extrato = "Extrato de entregas - " + getNome() + "\n";
        if (entregas.isEmpty()) {
            extrato += "Nenhuma entrega realizada ainda.\n";
        }
        for (Entrega entrega : entregas) {
            extrato += entrega.getDataEntrega().format(formatoDataHora) + " | " + entrega + "\n";
        }
        extrato += String.format("Ganho de hoje (%s): R$ %.2f%n", hoje.format(formatoData), calcularGanhoDoDia(hoje));
        extrato += String.format("Ganho total: R$ %.2f", calcularGanhoTotal());
        return extrato;
    }

    @Override
    public void validar() throws ValidacaoException {
        super.validar();
        if(ValidadorUtil.isCpfValido(this.cpf) == false){
            throw new ValidacaoException("CPF do motoboy invalido.");
        }
        if(freteMinimo < 0){
            throw new ValidacaoException("Frete minimo com valor invalido.");
        }
        if(volumeMaximoDaBag <= 0){
            throw new ValidacaoException("Volume maximo da mochila do motoboy invalido.");
        }
    }

    @Override
    public String tipoDeUsuario() {
        return TIPO_MOTOBOY;
    }

    @Override
    public double calcularMediaDasNotas() {
        if(avaliacoes.isEmpty()) {
            return 0.0;
        }
        int somaNotas = 0;
        for (Avaliacao avaliacao : avaliacoes) {
            somaNotas += avaliacao.getNota();
        }
        return (double) somaNotas / avaliacoes.size();
    }

    @Override
    public String getNomeComNota() {
        double media = calcularMediaDasNotas();
        if(media == 0.0) {
            return this.getNome() + " (novo)";
        }
        return String.format("%s (%.1f)", getNome(), media);
    }
}