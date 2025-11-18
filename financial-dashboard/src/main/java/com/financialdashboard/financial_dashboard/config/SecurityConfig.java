package com.financialdashboard.financial_dashboard.config; // Confirme se o pacote está certo

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    @Value("${api.gateway.key}")
    private String apiGatewayKey;

    @Bean
    public ApiKeyAuthFilter apiKeyAuthFilter() {
        return new ApiKeyAuthFilter("X-API-KEY", apiGatewayKey);
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
            // 1. Desativa CSRF e CORS (não precisamos disso para API server-to-server)
            .csrf().disable()
            .cors().disable()
            
            // 2. IMPORTANTE: Desativa a tela de login HTML
            .formLogin().disable()
            .httpBasic().disable()
            
            // 3. Define que não vamos usar Cookies/Sessão (Stateless)
            .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            
            .and()
            
            // 4. Adiciona nosso filtro de API Key antes de tudo
            .addFilterBefore(apiKeyAuthFilter(), UsernamePasswordAuthenticationFilter.class)
            
            // 5. Configura as autorizações
            .authorizeRequests()
                // Permite que o filtro decida. Se o filtro passar, tá liberado.
                .antMatchers("/api/v1/core/**").permitAll() 
                .anyRequest().authenticated(); 
    }
}