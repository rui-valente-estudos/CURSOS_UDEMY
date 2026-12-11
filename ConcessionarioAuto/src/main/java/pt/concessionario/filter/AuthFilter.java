package pt.concessionario.filter;


import javax.inject.Inject;
import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import pt.concessionario.web.AuthBean;

import java.io.IOException;

@WebFilter("*.xhtml")
public class AuthFilter implements Filter {

    @Inject
    private AuthBean authBean;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        String uri = req.getRequestURI();

        // Permite aceder livremente à página de login e aos recursos CSS/JS do PrimeFaces
        boolean isLoginPage = uri.endsWith("/login.xhtml");
        boolean isResource = uri.contains("/javax.faces.resource/");

        if (isLoginPage || isResource || (authBean != null && authBean.isLogado())) {
            chain.doFilter(request, response);
        } else {
            res.sendRedirect(req.getContextPath() + "/login.xhtml");
        }
    }
}
