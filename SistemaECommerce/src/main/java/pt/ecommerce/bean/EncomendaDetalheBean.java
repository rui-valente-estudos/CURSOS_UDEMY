package pt.ecommerce.bean;

import pt.ecommerce.model.Encomenda;
import pt.ecommerce.service.EncomendaService;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Inject;
import javax.inject.Named;
import java.io.Serializable;

@Named
@ViewScoped
public class EncomendaDetalheBean implements Serializable {

    private static final long serialVersionUID = 6554628094979825394L;

	@Inject
    private EncomendaService encomendaService;

    private String codigoEncomenda;
    private Encomenda encomenda;

    public String carregarEncomenda() {
        if (codigoEncomenda != null && !codigoEncomenda.trim().isEmpty()) {
            this.encomenda = encomendaService.buscarPorCodigo(codigoEncomenda);
        }
        if (this.encomenda == null) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_WARN, "Aviso", "Encomenda não encontrada: " + codigoEncomenda));
            return "pretty:vendas-encomendas"; // Redireciona de volta à lista se o código não existir
        }
        return null; // Permanece na página de detalhe
    }

    // Getters e Setters
    public String getCodigoEncomenda() { return codigoEncomenda; }
    public void setCodigoEncomenda(String codigoEncomenda) { this.codigoEncomenda = codigoEncomenda; }
    public Encomenda getEncomenda() { return encomenda; }
}
