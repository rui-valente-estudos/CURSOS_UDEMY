package gestao.bean;


import java.io.IOException;
import java.io.Serializable;
import java.net.URLEncoder;
import javax.enterprise.context.SessionScoped;
import javax.faces.context.FacesContext;
import javax.inject.Named;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import gestao.model.UtilizadorSessao;

@Named
@SessionScoped
public class LoginBean implements Serializable {

    private static final long serialVersionUID = -4703461281008183409L;
	private static final String CLIENT_ID = "SEU_CLIENT_https://googleusercontent.com";
    private static final String REDIRECT_URI = "http://localhost:8080/LoginOAuth2GestaoClientes/oauth2callback";

    public void iniciarLoginOAuth() throws IOException {
        String url = "https://google.com?"
                + "client_id=" + URLEncoder.encode(CLIENT_ID, "UTF-8")
                + "&redirect_uri=" + URLEncoder.encode(REDIRECT_URI, "UTF-8")
                + "&response_type=code"
                + "&scope=" + URLEncoder.encode("openid email profile", "UTF-8");

        FacesContext.getCurrentInstance().getExternalContext().redirect(url);
    }

    // Login simulado para testes rápidos sem configurar Google Cloud
    public String loginSimulado(String perfil) {
        HttpServletRequest req = (HttpServletRequest) FacesContext.getCurrentInstance().getExternalContext().getRequest();
        UtilizadorSessao user = "ADMIN".equals(perfil)
                ? new UtilizadorSessao("Administrador Teste", "admin@suaempresa.pt", "ADMIN")
                : new UtilizadorSessao("Funcionário Teste", "func@suaempresa.pt", "FUNCIONARIO");
        req.getSession().setAttribute("utilizadorLogado", user);
        return "/app/clientes.xhtml?faces-redirect=true";
    }

    public String logout() {
        HttpSession session = (HttpSession) FacesContext.getCurrentInstance().getExternalContext().getSession(false);
        if (session != null) session.invalidate();
        return "/login.xhtml?faces-redirect=true";
    }

    public UtilizadorSessao getUtilizador() {
        HttpSession session = (HttpSession) FacesContext.getCurrentInstance().getExternalContext().getSession(false);
        return (session != null) ? (UtilizadorSessao) session.getAttribute("utilizadorLogado") : null;
    }
}
