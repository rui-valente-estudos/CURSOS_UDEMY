package gestao.security;


import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import org.json.JSONObject;
import gestao.model.UtilizadorSessao;

@WebServlet("/oauth2callback")
public class OAuthCallbackServlet extends HttpServlet {

	
    private static final long serialVersionUID = 4950537483989918922L;
	private static final String CLIENT_ID = "SEU_CLIENT_https://googleusercontent.com";
    private static final String CLIENT_SECRET = "SEU_CLIENT_SECRET";
    private static final String REDIRECT_URI = "http://localhost:8080/LoginOAuth2GestaoClientes/oauth2callback";
    
    // E-mail que terá permissão de ADMIN (os restantes serão FUNCIONARIO)
    private static final String ADMIN_EMAIL = "admin@suaempresa.pt";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String code = req.getParameter("code");
        if (code == null || code.isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/login.xhtml?erro=oauth");
            return;
        }

        try {
            // 1. Trocar o 'code' pelo 'access_token'
            String tokenParams = "code=" + URLEncoder.encode(code, "UTF-8")
                    + "&client_id=" + URLEncoder.encode(CLIENT_ID, "UTF-8")
                    + "&client_secret=" + URLEncoder.encode(CLIENT_SECRET, "UTF-8")
                    + "&redirect_uri=" + URLEncoder.encode(REDIRECT_URI, "UTF-8")
                    + "&grant_type=authorization_code";

            String tokenResponse = postRequest("https://googleapis.com", tokenParams);
            JSONObject tokenJson = new JSONObject(tokenResponse);
            String accessToken = tokenJson.getString("access_token");

            // 2. Obter dados do utilizador na API do Google
            String userInfoResponse = getRequest("https://googleapis.com" + accessToken);
            JSONObject userJson = new JSONObject(userInfoResponse);

            String email = userJson.getString("email");
            String nome = userJson.optString("name", email);

            // 3. Definir perfil (RBAC simples)
            String perfil = email.equalsIgnoreCase(ADMIN_EMAIL) ? "ADMIN" : "FUNCIONARIO";

            UtilizadorSessao user = new UtilizadorSessao(nome, email, perfil);
            req.getSession().setAttribute("utilizadorLogado", user);

            resp.sendRedirect(req.getContextPath() + "/app/clientes.xhtml");

        } catch (Exception e) {
            e.printStackTrace();
            resp.sendRedirect(req.getContextPath() + "/login.xhtml?erro=falha");
        }
    }

    private String postRequest(String urlStr, String params) throws IOException {
        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setDoOutput(true);
        try (OutputStream os = conn.getOutputStream()) {
            os.write(params.getBytes("UTF-8"));
        }
        return readStream(conn.getInputStream());
    }

    private String getRequest(String urlStr) throws IOException {
        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        return readStream(conn.getInputStream());
    }

    private String readStream(InputStream is) throws IOException {
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, "UTF-8"))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
            return sb.toString();
        }
    }
}
