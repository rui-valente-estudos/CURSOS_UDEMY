package pt.ecommerce.model;


public enum EstadoEncomenda {
    PENDENTE("Pendente"),
    PAGO("Pago"),
    EM_PREPARACAO("Em Preparação"),
    ENVIADO("Enviado"),
    ENTREGUE("Entregue"),
    CANCELADO("Cancelado");

    private final String descricao;

    EstadoEncomenda(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
