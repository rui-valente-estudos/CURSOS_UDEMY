package pt.ecommerce.filter; // Ajuste para o pacote do seu projeto

import pt.ecommerce.model.Utilizador;
import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@WebFilter(filterName = "SegurancaRotaFilter", urlPatterns = {"/*"})
public class SegurancaRotaFilter implements Filter {

    private static final List<String> ROTAS_ADMIN = Arrays.asList(
        "/admin/utilizadores", "/admin/utilizadores.xhtml",
        "/admin/funcionarios", "/admin/funcionarios.xhtml"
    );

    private static final List<String> ROTAS_FUNCIONARIO = Arrays.asList(
        "/catalogo/stocks",      "/catalogo/stocks.xhtml",
        "/vendas/encomendas",    "/vendas/encomendas.xhtml",
        "/logistica/envios",     "/logistica/envios.xhtml",
        "/logistica/entregas",   "/logistica/entregas.xhtml",
        "/relatorios/encomendas","/relatorios/rel_encomendas.xhtml",
        "/relatorios/entregas",  "/relatorios/rel_entregas.xhtml",
        "/relatorios/stock",     "/relatorios/rel_stock.xhtml",
        "/relatorios/faturacao", "/relatorios/rel_faturacao.xhtml"
    );

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {}

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        String path = req.getRequestURI().substring(req.getContextPath().length());

        // 1. Recursos públicos
        boolean recursoPublico = path.equals("")
               // || path.equals("/")
                || path.startsWith("/entrar")
                || path.contains("login.xhtml")
                || path.contains("javax.faces.resource")
                || path.startsWith("/api/")
                || path.startsWith("/LogisticaWS");

        if (recursoPublico) {
            chain.doFilter(request, response);
            return;
        }

        // 2. Verifica sessão
        HttpSession session = req.getSession(false);
        Utilizador utilizador = (session != null) ? (Utilizador) session.getAttribute("utilizadorLogado") : null;

        if (utilizador == null) {
            res.sendRedirect(req.getContextPath() + "/entrar");
            return;
        }

        // 3. ADMIN passa sem restrições em qualquer rota interna
        String perfil = utilizador.getPerfil().getNome();
        if ("ADMIN".equalsIgnoreCase(perfil)) {
            configurarNoCache(res);
            chain.doFilter(request, response);
            return;
        }

        // 4. Restrições para não-ADMIN
        boolean isFuncionario = "FUNCIONARIO".equalsIgnoreCase(perfil);

        if (correspondeRota(path, ROTAS_ADMIN)) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN, "Acesso reservado a Administradores.");
            return;
        }

        if (correspondeRota(path, ROTAS_FUNCIONARIO) && !isFuncionario) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN, "Acesso reservado a Funcionários.");
            return;
        }

        configurarNoCache(res);
        chain.doFilter(request, response);
    }

    private void configurarNoCache(HttpServletResponse res) {
        res.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        res.setHeader("Pragma", "no-cache");
        res.setDateHeader("Expires", 0);
    }

    private boolean correspondeRota(String path, List<String> rotas) {
        for (String r : rotas) {
            if (path.equals(r) || path.startsWith(r + "/") || path.startsWith(r + "?")) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void destroy() {}
}
