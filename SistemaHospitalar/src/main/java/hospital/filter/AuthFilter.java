package hospital.filter;

import java.io.IOException;

import javax.inject.Inject;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import hospital.controller.LoginBean;

//@WebFilter("/") 
public class AuthFilter implements Filter {

	    @Inject
	    private LoginBean loginBean;

	    @Override
	    public void init(FilterConfig filterConfig) throws ServletException {
	    }

	    @Override
	    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) throws IOException, ServletException {
	        HttpServletRequest request = (HttpServletRequest) req;
	        HttpServletResponse response = (HttpServletResponse) res;

	        String contextPath = request.getContextPath(); // Ex: /SistemaHospitalar
	        String uri = request.getRequestURI();          // Ex: /SistemaHospitalar/ ou /SistemaHospitalar/login

	        // 1. Caminhos públicos permitidos no arranque
	        boolean isRoot = uri.equals(contextPath) || uri.equals(contextPath + "/");
	        boolean isLoginPage = uri.equals(contextPath + "/login") || uri.endsWith("/login.xhtml");
	        
	        // 2. Recursos estáticos (CSS/JS do PrimeFaces) e Web Services
	        boolean isStaticOrWs = uri.contains("/javax.faces.resource/") 
	                            || uri.contains("/resources/") 
	                            || uri.contains("/api/") 
	                            || uri.contains("/ConsultaSoapWS");

	        boolean isAutenticado = (loginBean != null && loginBean.isLogado());

	        // Se já estiver logado e tentar ir para o login ou raiz, redireciona direto para o painel
	        if (isAutenticado && (isRoot || isLoginPage)) {
	            response.sendRedirect(contextPath + "/painel");
	            return;
	        }
	        // Permite passagem se for rota pública ou se estiver autenticado
	        if (isRoot || isLoginPage || isStaticOrWs || isAutenticado) {
	            chain.doFilter(req, res);
	        } else {
	            // Bloqueia rotas protegidas (/painel, /agenda-consultas, etc.) e envia para o login
	            response.sendRedirect(contextPath + "/login");
	        }
	        
//-------------- NOVO PARA CONTROLAR ACESSO DOS UTILIZADORES ----------------
//	        // 3. Bloqueio de utilizadores não autenticados
//	        if (!isLoginPage && !isStaticOrWs && !isAutenticado) {
//	            response.sendRedirect(contextPath + "/login");
//	            return;
//	        }
//
	     // 4. Controlo de Permissões por Perfil (RBAC)
//	        if (isAutenticado && !isStaticOrWs) {
//	            boolean isRotaApenasMedico = uri.contains("/gestao-utilizadores") 
//	                                      || uri.endsWith("/pages/utilizadores.xhtml");
//
//	            if (isRotaApenasMedico && !loginBean.isMedico()) {
//	                response.sendRedirect(contextPath + "/acesso-negado");
//	                return;
//	            }
//	        }
//
//	        chain.doFilter(req, res);
	        //---------------------------------------------------------------------------------
	               	      
	    }

	    @Override
	    public void destroy() {
	    }

}