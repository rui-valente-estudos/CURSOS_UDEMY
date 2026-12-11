package bean;


import java.io.Serializable;
import javax.ejb.EJB;
import javax.enterprise.context.RequestScoped;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.inject.Named;

import jms.ProdutorJMS;

@Named
@RequestScoped
public class MensagemBean implements Serializable {

    private static final long serialVersionUID = 1586589253512713601L;

	private String conteudo;

    @EJB
    private ProdutorJMS produtorJMS;

    public void enviar() {
        produtorJMS.enviarMensagem(conteudo);
        FacesContext.getCurrentInstance().addMessage(null, 
            new FacesMessage("Mensagem enviada para a fila JMS!"));
        this.conteudo = "";
    }

    public String getConteudo() { return conteudo; }
    public void setConteudo(String conteudo) { this.conteudo = conteudo; }
}