package web;

import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Inject;
import javax.inject.Named;

import model.Pagamento;
import service.PagamentoService;

import java.io.Serializable;
import java.util.List;

@Named
@ViewScoped
public class PagamentoBean implements Serializable {

    private static final long serialVersionUID = 2865120067678369828L;

	@Inject
    private PagamentoService service;

    private Pagamento novoPagamento;
    private List<Pagamento> listaPagamentos;

    @PostConstruct
    public void init() {
        novoPagamento = new Pagamento();
        atualizarLista();
    }

    public void pagar() {
        service.submeterPagamento(novoPagamento);
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Submetido", "Pagamento gravado via Outbox!"));
        novoPagamento = new Pagamento();
        atualizarLista();
    }

    public void testarIdempotencia(Pagamento p) {
        service.reenviarDuplicadoParaTeste(p);
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_WARN, "Teste Idempotência", "Evento duplicado colocado no Outbox!"));
    }

    public void atualizarLista() {
        listaPagamentos = service.listarTodos();
    }

    public Pagamento getNovoPagamento() { return novoPagamento; }
    public List<Pagamento> getListaPagamentos() { return listaPagamentos; }
}
