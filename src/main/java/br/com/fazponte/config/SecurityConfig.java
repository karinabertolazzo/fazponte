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

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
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
                "https://faz-ponte-web.vercel.app",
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
            .cors(cors -> cors
                    .configurationSource(corsConfigurationSource())
            )

            .csrf(AbstractHttpConfigurer::disable)

            .sessionManagement(session -> session
                    .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            .authorizeHttpRequests(auth -> auth

                // PERMITE ENCAMINHAMENTOS INTERNOS DE ERRO
                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()

                // DOCUMENTAÇÃO SWAGGER PÚBLICA
                .requestMatchers(
                        "/swagger",
                        "/swagger/**",
                        "/swagger-ui/**",
                        "/swagger-ui.html",
                        "/v3/api-docs",
                        "/v3/api-docs/**"
                ).permitAll()

                // LOGIN E CADASTROS PÚBLICOS
                .requestMatchers(HttpMethod.POST,
                        "/api/auth/login",
                        "/api/usuarios",
                        "/api/ongs",
                        "/auth/login",
                        "/usuarios",
                        "/ongs"
                ).permitAll()

                // PERFIL DO USUÁRIO: EXIGE AUTENTICAÇÃO
                .requestMatchers(
                        "/api/usuarios/me",
                        "/api/usuarios/me/**",
                        "/usuarios/me",
                        "/usuarios/me/**"
                ).authenticated()

                // MINHA ONG: EXIGE AUTENTICAÇÃO
                .requestMatchers(
                        "/api/ongs/minha",
                        "/ongs/minha"
                ).authenticated()

                // CONSULTA PÚBLICA DA LISTA DE ONGS
                .requestMatchers(HttpMethod.GET,
                        "/api/ongs",
                        "/ongs"
                ).permitAll()

                // CONSULTA PÚBLICA DE UMA ONG PELO ID
                .requestMatchers(HttpMethod.GET,
                        "/api/ongs/*",
                        "/ongs/*"
                ).permitAll()

                // MINHAS CAMPANHAS (lista e edição): EXIGE AUTENTICAÇÃO
                .requestMatchers(HttpMethod.GET,
                        "/api/campanhas/minhas",
                        "/api/campanhas/minhas/**",
                        "/campanhas/minhas",
                        "/campanhas/minhas/**"
                ).authenticated()

                // CONSULTAS PÚBLICAS DE CAMPANHAS
                .requestMatchers(HttpMethod.GET,
                        "/api/campanhas",
                        "/api/campanhas/**",
                        "/campanhas",
                        "/campanhas/**"
                ).permitAll()

                // CONSULTA PÚBLICA DAS IMAGENS DAS CAMPANHAS
                // (o envio, POST /api/imagens, exige login)
                .requestMatchers(HttpMethod.GET,
                        "/api/imagens/**",
                        "/imagens/**"
                ).permitAll()

                // CONSULTAS PÚBLICAS DE NECESSIDADES
                .requestMatchers(HttpMethod.GET,
                        "/api/necessidades",
                        "/api/necessidades/**",
                        "/necessidades",
                        "/necessidades/**"
                ).permitAll()

                // CONSULTAS PÚBLICAS DE ATIVIDADES VOLUNTÁRIAS
                .requestMatchers(HttpMethod.GET,
                        "/api/atividades-voluntarias",
                        "/api/atividades-voluntarias/**",
                        "/atividades-voluntarias",
                        "/atividades-voluntarias/**"
                ).permitAll()

                // CONSULTA PÚBLICA DAS PROGRAMAÇÕES
                .requestMatchers(HttpMethod.GET,
                        "/api/programacoes-campanha/campanha/**",
                        "/programacoes-campanha/campanha/**"
                ).permitAll()

                // CONSULTA PÚBLICA DAS CARTINHAS
                .requestMatchers(HttpMethod.GET,
                        "/api/cartinhas/campanha/**",
                        "/cartinhas/campanha/**"
                ).permitAll()

                // DEMAIS ROTAS EXIGEM AUTENTICAÇÃO
                .anyRequest().authenticated()
            )

            // FILTRO JWT ANTES DA AUTENTICAÇÃO PADRÃO
            .addFilterBefore(
                    jwtAuthenticationFilter,
                    UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }

    @Bean
    public org.springframework.web.client.RestClient.Builder restClientBuilder() {
        return org.springframework.web.client.RestClient.builder();
    }
}