package gestao.security;


import java.io.IOException;
import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.*;
import gestao.model.UtilizadorSessao;

@WebFilter("/app/*")
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        HttpSession session = req.getSession(false);

        UtilizadorSessao user = (session != null) ? (UtilizadorSessao) session.getAttribute("utilizadorLogado") : null;

        // 1. Verifica se está autenticado
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login.xhtml");
            return;
        }

        // 2. Bloqueia acesso à página de criação caso não seja ADMIN
        String uri = req.getRequestURI();
        if (uri.contains("novo-cliente.xhtml") && !user.isAdmin()) {
            resp.sendRedirect(req.getContextPath() + "/app/clientes.xhtml?acessoNegado=true");
            return;
        }

        chain.doFilter(request, response);
    }

    @Override public void init(FilterConfig filterConfig) {}
    @Override public void destroy() {}
}
