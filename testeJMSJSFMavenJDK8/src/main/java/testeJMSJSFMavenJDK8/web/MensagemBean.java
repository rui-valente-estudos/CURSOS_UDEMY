/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package testeJMSJSFMavenJDK8.web;

/**
 *
 * @author rui
 */
import java.io.Serializable;
import javax.enterprise.context.RequestScoped;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import javax.inject.Named;
import testeJMSJSFMavenJDK8.jms.ProdutorJMS;


@Named
@RequestScoped
public class MensagemBean implements Serializable{

    private String texto;

    @Inject
    private ProdutorJMS produtor;

    public void enviar() {
        produtor.enviarMensagem(texto);
        FacesContext.getCurrentInstance().addMessage(null, 
            new FacesMessage("Mensagem enviada para a fila com sucesso!"));
        this.texto = "";
    }

    public String getTexto() { return texto; }
    public void setTexto(String texto) { this.texto = texto; }
}
