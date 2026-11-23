package br.ufjf.rufood.model.enums;

public enum SituacaoPedido {
    AGUARDANDO_ACEITE("Aguardando aceite."),
    EM_PREPARO("Em preparo."),
    EM_ENTREGA("Em entrega."),
    ENTREGUE("Entregue."),
    RECUSADO("Recusado.");

    // Atributo de instância encapsulado e imutável: cada constante possui sua própria descrição
    private final String descricao;

    // Os construtores de uma estrutura enum em Java é sempre privada
    private SituacaoPedido(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
