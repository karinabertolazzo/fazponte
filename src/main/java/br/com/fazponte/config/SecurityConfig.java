
package br.com.fazponte.config;

import java.util.List;

import jakarta.servlet.DispatcherType;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import br.com.fazponte.security.JwtAuthenticationFilter;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration config = new CorsConfiguration();

        config.setAllowedOrigins(List.of(
                "http://localhost:5173"
        ));

        config.setAllowedMethods(List.of(
                "GET",
                "POST",
                "PUT",
                "PATCH",
                "DELETE",
                "OPTIONS"
        ));

        config.setAllowedHeaders(List.of(
                "Authorization",
                "Content-Type",
                "Accept"
        ));

        config.setAllowCredentials(false);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", config);

        return source;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
            // Configuração de CORS
            .cors(cors -> cors
                    .configurationSource(corsConfigurationSource())
            )

            // API utiliza JWT, sem autenticação por sessão
            .csrf(AbstractHttpConfigurer::disable)

            .sessionManagement(session -> session
                    .sessionCreationPolicy(
                            SessionCreationPolicy.STATELESS
                    )
            )

            // Regras de acesso
            .authorizeHttpRequests(auth -> auth

                // Permite encaminhamentos internos de erro
                .dispatcherTypeMatchers(
                        DispatcherType.ERROR
                ).permitAll()

                // Documentação Swagger pública
                .requestMatchers(
                        "/swagger-ui/**",
                        "/swagger-ui.html",
                        "/v3/api-docs/**"
                ).permitAll()

                // Login e cadastros públicos
                .requestMatchers(HttpMethod.POST,
                        "/api/auth/login",
                        "/api/usuarios",
                        "/api/ongs"
                ).permitAll()

                // Minha ONG: exige autenticação
                .requestMatchers(
                        "/api/ongs/minha"
                ).authenticated()

                // Consulta pública da lista de ONGs
                .requestMatchers(HttpMethod.GET,
                        "/api/ongs"
                ).permitAll()

                // Consulta pública de uma ONG pelo ID
                .requestMatchers(HttpMethod.GET,
                        "/api/ongs/*"
                ).permitAll()

                // Consultas públicas de campanhas
                .requestMatchers(HttpMethod.GET,
                        "/api/campanhas",
                        "/api/campanhas/**"
                ).permitAll()

                // Consultas públicas de necessidades
                .requestMatchers(HttpMethod.GET,
                        "/api/necessidades",
                        "/api/necessidades/**"
                ).permitAll()

                // Consultas públicas de atividades voluntárias
                .requestMatchers(HttpMethod.GET,
                        "/api/atividades-voluntarias",
                        "/api/atividades-voluntarias/**"
                ).permitAll()

                // Qualquer outra rota exige autenticação
                .anyRequest().authenticated()
            )

            // Filtro JWT antes da autenticação padrão
            .addFilterBefore(
                    jwtAuthenticationFilter,
                    UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}
