package gestao.bean;


import java.io.Serializable;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Inject;
import javax.inject.Named;
import gestao.model.Cliente;
import gestao.model.Notificacao;
import gestao.service.ClienteService;

@Named
@ViewScoped
public class ClienteBean implements Serializable {

    private static final long serialVersionUID = 5841683269596561349L;

	@Inject
    private ClienteService clienteService;

    private Cliente novoCliente = new Cliente();
    private List<Cliente> clientes;
    private List<Cliente> clientesFiltrados;
    private List<Notificacao> notificacoes;

    @PostConstruct
    public void init() {
        carregarDados();
    }

    public void carregarDados() {
        clientes = clienteService.listarTodos();
        notificacoes = clienteService.listarNotificacoesNaoLidas();
    }

    public String salvar() {
        try {
            clienteService.criarCliente(novoCliente);
            FacesContext.getCurrentInstance().getExternalContext().getFlash().setKeepMessages(true);
            FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Cliente criado! E-mail e notificação em processamento."));
            return "/app/clientes.xhtml?faces-redirect=true";
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Não foi possível gravar o cliente."));
            return null;
        }
    }

    public void limparNotificacoes() {
        clienteService.marcarNotificacoesComoLidas();
        notificacoes = clienteService.listarNotificacoesNaoLidas();
    }

    // Getters e Setters
    public Cliente getNovoCliente() { return novoCliente; }
    public void setNovoCliente(Cliente novoCliente) { this.novoCliente = novoCliente; }
    public List<Cliente> getClientes() { return clientes; }
    public List<Cliente> getClientesFiltrados() { return clientesFiltrados; }
    public void setClientesFiltrados(List<Cliente> clientesFiltrados) { this.clientesFiltrados = clientesFiltrados; }
    public List<Notificacao> getNotificacoes() { return notificacoes; }
}
