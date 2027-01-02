package portaladm_backend_api.utils;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import portaladm_backend_api.Service.AuthService;

/**
 * Segurança da API: tudo exige login (token Bearer), menos o login, o cadastro do primeiro administrador
 * e o formulário de demonstração do site.
 * A sessão é guardada no banco (AuthService), então aqui o Spring Security fica sem estado (STATELESS).
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain apiSecurity(HttpSecurity http, AuthService authService) throws Exception {
        ApiAuthErrorHandler errors = new ApiAuthErrorHandler();

        http
                // Sem cookies de sessão: o token vai no cabeçalho Authorization, então CSRF não se aplica.
                .csrf(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers(HttpMethod.POST, "/api/v1/auth/login", "/api/v1/auth/setup").permitAll()
                        // Formulário de demonstração do site. Única gravação pública: tem campos fixos e limite de pedidos.
                        .requestMatchers(HttpMethod.POST, "/api/v1/public/leads").permitAll()
                        // Página de erro do Spring Boot: sem isto um erro interno viraria 401.
                        .requestMatchers("/error").permitAll()
                        // O resto (inclusive rotas que não existem) exige login. Rota nova já nasce protegida.
                        .anyRequest().authenticated())
                .exceptionHandling(handling -> handling
                        .authenticationEntryPoint(errors)
                        .accessDeniedHandler(errors))
                .addFilterBefore(new BearerTokenFilter(authService), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * Existe só para o Spring Boot NÃO criar o usuário padrão ("user" com uma senha gerada no log).
     * O login não passa por aqui: é o AuthService que confere email e senha.
     */
    @Bean
    public UserDetailsService noUserDetails() {
        return username -> {
            throw new UsernameNotFoundException("O login é feito pelo AuthService, não por UserDetailsService.");
        };
    }
}
