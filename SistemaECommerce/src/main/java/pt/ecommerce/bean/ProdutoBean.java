package pt.ecommerce.bean;

import pt.ecommerce.model.Categoria;
import pt.ecommerce.model.Produto;
import pt.ecommerce.service.ProdutoService;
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
public class ProdutoBean implements Serializable {

    private static final long serialVersionUID = 3724263174480672110L;

	@Inject
    private ProdutoService produtoService;

    private List<Produto> produtos;
    private List<Categoria> categorias;
    private Produto produtoSelecionado;

    @PostConstruct
    public void init() {
        produtos = produtoService.listarTodos();
        categorias = produtoService.listarCategorias();
        produtoSelecionado = new Produto();
    }

    public void novoProduto() {
        this.produtoSelecionado = new Produto();
    }

    public void guardar() {
        try {
            produtoService.guardar(produtoSelecionado);
            produtos = produtoService.listarTodos();
            addMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Produto guardado com sucesso.");
        } catch (Exception e) {
            addMessage(FacesMessage.SEVERITY_ERROR, "Erro", e.getMessage());
        }
    }

    public void remover(Produto prod) {
        try {
            produtoService.remover(prod.getId());
            produtos.remove(prod);
            addMessage(FacesMessage.SEVERITY_INFO, "Removido", "Produto removido.");
        } catch (Exception e) {
            addMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Não foi possível remover o produto.");
        }
    }

    private void addMessage(FacesMessage.Severity severity, String summary, String detail) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(severity, summary, detail));
    }

    // Getters e Setters
    public List<Produto> getProdutos() { return produtos; }
    public List<Categoria> getCategorias() { return categorias; }
    public Produto getProdutoSelecionado() { return produtoSelecionado; }
    public void setProdutoSelecionado(Produto produtoSelecionado) { this.produtoSelecionado = produtoSelecionado; }
}
