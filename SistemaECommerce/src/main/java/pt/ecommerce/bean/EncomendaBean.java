package pt.ecommerce.bean;

import pt.ecommerce.exception.NegocioException;
import pt.ecommerce.model.*;
import pt.ecommerce.service.EncomendaService;
import pt.ecommerce.service.ProdutoService;
import pt.ecommerce.service.UtilizadorService;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Inject;
import javax.inject.Named;
import java.io.Serializable;
import java.util.List;
import java.util.UUID;

@Named
@ViewScoped
public class EncomendaBean implements Serializable {

    private static final long serialVersionUID = 3093962926593319128L;

	@Inject
    private EncomendaService encomendaService;

    @Inject
    private ProdutoService produtoService;

    @Inject
    private UtilizadorService utilizadorService;

    private List<Encomenda> encomendas;
    private List<Produto> produtosDisponiveis;
    private List<Utilizador> clientes;

    private Encomenda novaEncomenda;
    private Produto produtoEscolhido;
    private Integer quantidadeEscolhida = 1;

    @PostConstruct
    public void init() {
        encomendas = encomendaService.listarTodas();
        produtosDisponiveis = produtoService.listarTodos();
        clientes = utilizadorService.listarTodos();
        prepararNovaEncomenda();
    }

    public void prepararNovaEncomenda() {
        novaEncomenda = new Encomenda();
        novaEncomenda.setCodigoEncomenda("ENC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
    }

    public void adicionarItem() {
        if (produtoEscolhido != null && quantidadeEscolhida > 0) {
            ItemEncomenda item = new ItemEncomenda();
            item.setProduto(produtoEscolhido);
            item.setQuantidade(quantidadeEscolhida);
            item.setPrecoUnitario(produtoEscolhido.getPreco());
            novaEncomenda.getItens().add(item);
            quantidadeEscolhida = 1;
        }
    }

    public void finalizarPedido() {
        try {
            encomendaService.processarPedido(novaEncomenda);
            encomendas = encomendaService.listarTodas();
            prepararNovaEncomenda();
            FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Pedido Processado", "Encomenda registada e fatura enviada para processamento."));
        } catch (NegocioException e) {
            FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro de Stock/Negócio", e.getMessage()));
        }
    }

    // Getters e Setters
    public List<Encomenda> getEncomendas() { return encomendas; }
    public List<Produto> getProdutosDisponiveis() { return produtosDisponiveis; }
    public List<Utilizador> getClientes() { return clientes; }
    public Encomenda getNovaEncomenda() { return novaEncomenda; }
    public Produto getProdutoEscolhido() { return produtoEscolhido; }
    public void setProdutoEscolhido(Produto produtoEscolhido) { this.produtoEscolhido = produtoEscolhido; }
    public Integer getQuantidadeEscolhida() { return quantidadeEscolhida; }
    public void setQuantidadeEscolhida(Integer quantidadeEscolhida) { this.quantidadeEscolhida = quantidadeEscolhida; }
}
