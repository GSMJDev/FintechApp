package com.financialdashboard.financial_dashboard.config;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collections;

// 1. Estende OncePerRequestFilter (Isso corrige o erro "cannot be converted to Filter")
public class ApiKeyAuthFilter extends OncePerRequestFilter {

    private final String headerName;
    private final String expectedKey;

    // 2. Construtor que recebe os argumentos (Isso corrige o erro do construtor)
    public ApiKeyAuthFilter(String headerName, String expectedKey) {
        this.headerName = headerName;
        this.expectedKey = expectedKey;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                    HttpServletResponse response, 
                                    FilterChain filterChain) 
                                    throws ServletException, IOException {

        // Tenta pegar a chave do cabeçalho
        String requestKey = request.getHeader(headerName);

        // Se a chave vier e for igual à esperada
        if (requestKey != null && requestKey.equals(expectedKey)) {
            
            // Cria uma autenticação "falsa" mas válida para o Spring Security
            UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                "API_CLIENT", // Nome do usuário
                null,         // Senha (nulo pois já validamos a chave)
                Collections.emptyList() // Permissões (lista vazia)
            );

            // Diz ao Spring: "Esse cara está logado!"
            SecurityContextHolder.getContext().setAuthentication(auth);
        }

        // Continua o fluxo (vai para o Controller)
        filterChain.doFilter(request, response);
    }
}