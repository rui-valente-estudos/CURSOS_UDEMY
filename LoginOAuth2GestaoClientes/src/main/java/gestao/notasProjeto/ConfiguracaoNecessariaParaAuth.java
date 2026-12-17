package gestao.notasProjeto;


/**
 Para suportar Google, GitHub, Keycloak e Azure AD no mesmo sistema com ScribeJava 8.3.1 (já incluído no seu pom.xml), a melhor abordagem é criar uma Fábrica Dinâmica de OAuth 2.0 que configura as URLs de autorização, os escopos e os endpoints de leitura de perfil consoante o fornecedor escolhido no ecrã de login.

1. Configurar Credenciais nos Portais (Callback URL)

Em todos os 4 portais, registe exatamente a mesma URL de redirecionamento (Callback):
http://localhost:8080/gestao-clientes/oauth2callback
• Google Cloud Console: APIs e Serviços > Credenciais > Criar ID do cliente OAuth (Aplicação Web).
• GitHub: Settings > Developer settings > OAuth Apps > New OAuth App.
• Keycloak: Clients > Create client (Client authentication: ON, Standard flow: ON).
• Azure AD (Microsoft Entra ID): Registos de aplicações > Novo registo (Plataforma: Web).

2. Fábrica de Fornecedores (OAuthProviderFactory.java)

Crie esta classe no pacote pt.empresa.security para centralizar os 4 fornecedores:
java
package pt.empresa.security;

import com.github.scribejava.apis.GitHubApi;
import com.github.scribejava.apis.GoogleApi20;
import com.github.scribejava.apis.KeycloakApi;
import com.github.scribejava.apis.MicrosoftAzureActiveDirectory20Api;
import com.github.scribejava.core.builder.ServiceBuilder;
import com.github.scribejava.core.oauth.OAuth20Service;

public class OAuthProviderFactory {

    public static final String CALLBACK_URL = "http://localhost:8080/gestao-clientes/oauth2callback";

    // --- CREDENCIAIS GOOGLE ---
    private static final String GOOGLE_ID = "SEU_GOOGLE_CLIENT_ID";
    private static final String GOOGLE_SECRET = "SEU_GOOGLE_CLIENT_SECRET";

    // --- CREDENCIAIS GITHUB ---
    private static final String GITHUB_ID = "SEU_GITHUB_CLIENT_ID";
    private static final String GITHUB_SECRET = "SEU_GITHUB_CLIENT_SECRET";

    // --- CREDENCIAIS KEYCLOAK ---
    private static final String KEYCLOAK_URL = "http://localhost:8180/auth"; // Sem barra no final
    private static final String KEYCLOAK_REALM = "meu-realm";
    private static final String KEYCLOAK_ID = "gestao-clientes";
    private static final String KEYCLOAK_SECRET = "SEU_KEYCLOAK_CLIENT_SECRET";

    // --- CREDENCIAIS AZURE AD (ENTRA ID) ---
    private static final String AZURE_TENANT = "common"; // Ou o seu Tenant ID específico
    private static final String AZURE_ID = "SEU_AZURE_CLIENT_ID";
    private static final String AZURE_SECRET = "SEU_AZURE_CLIENT_SECRET";

    public static OAuth20Service getService(String provider) {
        switch (provider.toUpperCase()) {
            case "GOOGLE":
                return new ServiceBuilder(GOOGLE_ID)
                        .apiSecret(GOOGLE_SECRET)
                        .defaultScope("email profile")
                        .callback(CALLBACK_URL)
                        .build(GoogleApi20.instance());

            case "GITHUB":
                return new ServiceBuilder(GITHUB_ID)
                        .apiSecret(GITHUB_SECRET)
                        .defaultScope("user:email")
                        .callback(CALLBACK_URL)
                        .build(GitHubApi.instance());

            case "KEYCLOAK":
                return new ServiceBuilder(KEYCLOAK_ID)
                        .apiSecret(KEYCLOAK_SECRET)
                        .defaultScope("openid email profile")
                        .callback(CALLBACK_URL)
                        .build(KeycloakApi.instance(KEYCLOAK_URL, KEYCLOAK_REALM));

            case "AZURE":
                return new ServiceBuilder(AZURE_ID)
                        .apiSecret(AZURE_SECRET)
                        .defaultScope("openid profile email User.Read")
                        .callback(CALLBACK_URL)
                        .build(MicrosoftAzureActiveDirectory20Api.custom(AZURE_TENANT));

            default:
                throw new IllegalArgumentException("Fornecedor OAuth inválido: " + provider);
        }
    }

    public static String getUserInfoEndpoint(String provider) {
        switch (provider.toUpperCase()) {
            case "GOOGLE":
                return "https://googleapis.com";
            case "GITHUB":
                return "https://github.com";
            case "KEYCLOAK":
                return KEYCLOAK_URL + "/realms/" + KEYCLOAK_REALM + "/protocol/openid-connect/userinfo";
            case "AZURE":
                return "https://microsoft.com";
            default:
                return null;
        }
    }
}
Use o código com cuidado.

3. Atualizar o LoginBean.java

Guarde na sessão qual foi o fornecedor selecionado pelo utilizador antes de o redirecionar:
java
package pt.empresa.bean;

import com.github.scribejava.core.oauth.OAuth20Service;
import pt.empresa.model.Utilizador;
import pt.empresa.security.OAuthProviderFactory;

import javax.enterprise.context.SessionScoped;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.inject.Named;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.Serializable;

@Named
@SessionScoped
public class LoginBean implements Serializable {

    public void iniciarLoginOAuth(String provider) throws IOException {
        ExternalContext ec = FacesContext.getCurrentInstance().getExternalContext();
        HttpSession session = (HttpSession) ec.getSession(true);
        
        // Guarda o fornecedor escolhido na sessão para usar no Callback
        session.setAttribute("oauthProvider", provider);

        try (OAuth20Service service = OAuthProviderFactory.getService(provider)) {
            String authUrl = service.getAuthorizationUrl();
            ec.redirect(authUrl);
        }
    }

    public Utilizador getUtilizadorLogado() {
        HttpSession session = (HttpSession) FacesContext.getCurrentInstance().getExternalContext().getSession(false);
        return (session != null) ? (Utilizador) session.getAttribute("utilizadorLogado") : null;
    }

    public String logout() {
        FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
        return "/login.xhtml?faces-redirect=true";
    }
}
Use o código com cuidado.

4. Atualizar o OAuthCallbackServlet.java

Cada fornecedor devolve o JSON do utilizador num formato ligeiramente diferente (por exemplo, o GitHub devolve um array de e-mails e o Azure AD usa mail ou userPrincipalName). Substitua o Servlet por este:
java
package pt.empresa.security;

import com.github.scribejava.core.model.OAuth2AccessToken;
import com.github.scribejava.core.model.OAuthRequest;
import com.github.scribejava.core.model.Response;
import com.github.scribejava.core.model.Verb;
import com.github.scribejava.core.oauth.OAuth20Service;
import org.json.JSONArray;
import org.json.JSONObject;
import pt.empresa.model.Utilizador;
import pt.empresa.service.UtilizadorService;

import javax.inject.Inject;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/oauth2callback")
public class OAuthCallbackServlet extends HttpServlet {

    @Inject
    private UtilizadorService utilizadorService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String code = req.getParameter("code");
        String provider = (String) req.getSession().getAttribute("oauthProvider");

        if (code == null || provider == null) {
            resp.sendRedirect("login.xhtml?erro=oauth");
            return;
        }

        try (OAuth20Service service = OAuthProviderFactory.getService(provider)) {
            OAuth2AccessToken accessToken = service.getAccessToken(code);
            String endpoint = OAuthProviderFactory.getUserInfoEndpoint(provider);

            OAuthRequest request = new OAuthRequest(Verb.GET, endpoint);
            service.signRequest(accessToken, request);

            try (Response response = service.execute(request)) {
                String email = extrairEmail(provider, response.getBody());

                if (email != null) {
                    Utilizador user = utilizadorService.buscarPorEmail(email);
                    if (user != null) {
                        req.getSession().setAttribute("utilizadorLogado", user);
                        resp.sendRedirect("app/consultaClientes.xhtml");
                        return;
                    }
                }
                resp.sendRedirect("login.xhtml?erro=nao_autorizado");
            }
        } catch (Exception e) {
            e.printStackTrace();
            resp.sendRedirect("login.xhtml?erro=falha");
        }
    }

    private String extrairEmail(String provider, String jsonBody) {
        switch (provider.toUpperCase()) {
            case "GOOGLE":
            case "KEYCLOAK":
                return new JSONObject(jsonBody).optString("email", null);

            case "AZURE":
                JSONObject azureJson = new JSONObject(jsonBody);
                String mail = azureJson.optString("mail", null);
                return (mail != null && !mail.isEmpty()) ? mail : azureJson.optString("userPrincipalName", null);

            case "GITHUB":
                // O GitHub retorna um array de objetos: [{"email":"x@y.com", "primary":true, ...}]
                JSONArray emails = new JSONArray(jsonBody);
                for (int i = 0; i < emails.length(); i++) {
                    JSONObject obj = emails.getJSONObject(i);
                    if (obj.optBoolean("primary", false)) {
                        return obj.getString("email");
                    }
                }
                return emails.length() > 0 ? emails.getJSONObject(0).getString("email") : null;

            default:
                return null;
        }
    }
}
Use o código com cuidado.

5. Atualizar a Página login.xhtml

Adicione os 4 botões no ecrã de login:
xml
<!DOCTYPE html>
<html xmlns="http://w3.org"
      xmlns:h="http://jcp.org"
      xmlns:p="http://primefaces.org">
<h:head>
    <title>Login - Sistema de Clientes</title>
</h:head>
<h:body style="display:flex; justify-content:center; align-items:center; height:100vh; background:#f4f4f4;">
    <p:panel header="Acesso ao Sistema (OAuth 2.0)" style="width:360px; text-align:center;">
        <h:form>
            <div style="display:flex; flex-direction:column; gap:10px;">
                <p:commandButton value="Entrar com Google" icon="pi pi-google"
                                 action="#{loginBean.iniciarLoginOAuth('GOOGLE')}"
                                 ajax="false" styleClass="ui-button-danger"/>

                <p:commandButton value="Entrar com GitHub" icon="pi pi-github"
                                 action="#{loginBean.iniciarLoginOAuth('GITHUB')}"
                                 ajax="false" styleClass="ui-button-secondary"/>

                <p:commandButton value="Entrar com Microsoft Azure AD" icon="pi pi-microsoft"
                                 action="#{loginBean.iniciarLoginOAuth('AZURE')}"
                                 ajax="false" styleClass="ui-button-info"/>

                <p:commandButton value="Entrar com Keycloak" icon="pi pi-shield"
                                 action="#{loginBean.iniciarLoginOAuth('KEYCLOAK')}"
                                 ajax="false" styleClass="ui-button-warning"/>
            </div>
        </h:form>

        <h:panelGroup rendered="#{param['erro'] != null}">
            <p style="color:red; margin-top:15px;">
                Falha na autenticação ou o e-mail não está registado na tabela <b>utilizador</b>.
            </p>
        </h:panelGroup>
    </p:panel>
</h:body>
</html>
Use o código com cuidado.
Nota Importante: Para o login funcionar, o e-mail associado à conta Google, GitHub, Azure ou Keycloak tem de existir previamente na tabela utilizador da base de dados MySQL com o perfil 'ADMIN' ou 'FUNCIONARIO'.
Se precisar avançar com a infraestrutura, posso gerar:
Os comandos CLI do WildFly 20 para configurar o Driver MySQL, Datasource, Fila JMS e Servidor SMTPUm Docker Compose completo com MySQL 5 e Keycloak já pré-configurados para testes locais
 */
