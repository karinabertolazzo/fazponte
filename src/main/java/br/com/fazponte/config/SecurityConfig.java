
package br.com.fazponte.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .csrf(AbstractHttpConfigurer::disable)
            .authorizeHttpRequests(auth -> auth

                // Documentação Swagger
                .requestMatchers(
                    "/swagger-ui/**",
                    "/swagger-ui.html",
                    "/v3/api-docs/**"
                ).permitAll()

                // Cadastros públicos
                .requestMatchers(HttpMethod.POST,
                    "/api/usuarios",
                    "/api/ongs"
                ).permitAll()

                // Consulta pública de ONGs
                .requestMatchers(HttpMethod.GET,
                    "/api/ongs",
                    "/api/ongs/**"
                ).permitAll()

                // Consulta pública de campanhas
                .requestMatchers(HttpMethod.GET,
                    "/api/campanhas",
                    "/api/campanhas/**"
                ).permitAll()

                // Consulta pública de necessidades
                .requestMatchers(HttpMethod.GET,
                    "/api/necessidades",
                    "/api/necessidades/**"
                ).permitAll()

                // Consulta pública de atividades voluntárias
                .requestMatchers(HttpMethod.GET,
                    "/api/atividades-voluntarias",
                    "/api/atividades-voluntarias/**"
                ).permitAll()

                // Operações temporariamente liberadas para testes locais
                .requestMatchers(HttpMethod.POST,
                    "/api/campanhas/ong/**",
                    "/api/necessidades/campanha/**",
                    "/api/atividades-voluntarias/campanha/**"
                ).permitAll()

                .requestMatchers(HttpMethod.PUT,
                    "/api/campanhas/**",
                    "/api/necessidades/**",
                    "/api/atividades-voluntarias/**"
                ).permitAll()

                .requestMatchers(HttpMethod.DELETE,
                    "/api/campanhas/**",
                    "/api/necessidades/**",
                    "/api/atividades-voluntarias/**"
                ).permitAll()

                // Demais rotas bloqueadas
                .anyRequest().denyAll()
            );

        return http.build();
    }
}
