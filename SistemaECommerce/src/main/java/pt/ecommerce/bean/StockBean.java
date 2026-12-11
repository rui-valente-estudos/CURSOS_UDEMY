package pt.ecommerce.bean;

import pt.ecommerce.model.Stock;
import pt.ecommerce.service.StockService;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Inject;
import javax.inject.Named;
import java.io.Serializable;
import java.util.List;

@Named
@ViewScoped
public class StockBean implements Serializable {

    private static final long serialVersionUID = 3201878656176771655L;

	@Inject
    private StockService stockService;

    private List<Stock> listaStocks;
    private Stock stockSelecionado;
    private Integer quantidadeAdicionar;

    @PostConstruct
    public void init() {
        listaStocks = stockService.listarTodos();
    }

    public void prepararReposicao(Stock stock) {
        this.stockSelecionado = stock;
        this.quantidadeAdicionar = 0;
    }

    public void adicionarStock() {
        try {
            stockService.reporStock(stockSelecionado.getId(), quantidadeAdicionar);
            listaStocks = stockService.listarTodos();
            FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Stock Atualizado", "Entrada registada com sucesso."));
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", e.getMessage()));
        }
    }

    // Getters e Setters
    public List<Stock> getListaStocks() { return listaStocks; }
    public Stock getStockSelecionado() { return stockSelecionado; }
    public void setStockSelecionado(Stock stockSelecionado) { this.stockSelecionado = stockSelecionado; }
    public Integer getQuantidadeAdicionar() { return quantidadeAdicionar; }
    public void setQuantidadeAdicionar(Integer quantidadeAdicionar) { this.quantidadeAdicionar = quantidadeAdicionar; }
}
