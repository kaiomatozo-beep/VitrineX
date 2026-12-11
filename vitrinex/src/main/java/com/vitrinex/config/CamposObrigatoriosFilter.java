package com.vitrinex.config;

import java.io.IOException;
import java.util.regex.Pattern;

import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Impede que o Spring Security tente autenticar um POST /login com campos
 * vazios ou com e-mail em formato inválido. Nesses casos o usuário volta para
 * a tela de login com a mensagem adequada e nenhuma consulta ao banco é feita.
 */
public class CamposObrigatoriosFilter extends OncePerRequestFilter {

    private static final Pattern FORMATO_EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        if ("POST".equalsIgnoreCase(request.getMethod()) && ehRequisicaoDeLogin(request)) {
            String email = request.getParameter("email");
            String senha = request.getParameter("senha");

            if (email == null || email.isBlank() || senha == null || senha.isEmpty()) {
                response.sendRedirect(request.getContextPath() + "/login?vazio=true");
                return;
            }
            if (!FORMATO_EMAIL.matcher(email.trim()).matches()) {
                response.sendRedirect(request.getContextPath() + "/login?emailInvalido=true");
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

    private boolean ehRequisicaoDeLogin(HttpServletRequest request) {
        String caminho = request.getRequestURI().substring(request.getContextPath().length());
        return "/login".equals(caminho);
    }
}
