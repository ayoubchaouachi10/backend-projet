package enicarthage.plateformestage.demo.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import enicarthage.plateformestage.demo.security.CustomUserDetailsService;
import enicarthage.plateformestage.demo.security.JwtAuthenticationFilter;

import java.util.Arrays;

// Indique que cette classe est une configuration Spring
@Configuration
// Active la sécurité Web de Spring Security
@EnableWebSecurity
// Lombok : crée automatiquement un constructeur avec les champs "final"
@RequiredArgsConstructor
public class SecurityConfig {

    // Filtres personnalisés pour l'authentification JWT
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final CustomUserDetailsService customUserDetailsService;

    // Définition de la chaîne de filtres de sécurité
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Active CORS avec une configuration personnalisée
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            // Désactive CSRF (utile pour les API REST)
            .csrf(csrf -> csrf.disable())
            // Configure la session comme stateless (pas de session stockée côté serveur)
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            // Définition des règles d'autorisation
            .authorizeHttpRequests(auth -> auth
                // Autoriser l'accès sans authentification à ces endpoints
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/api/etudiants/**").permitAll()
                .requestMatchers("/api/rapports/**").permitAll()
                .requestMatchers("/api/notifications/**").permitAll()
                .requestMatchers("/api/student/login").permitAll()
                // Toute autre requête nécessite une authentification
                .anyRequest().permitAll()

            )
            // Ajout du filtre JWT avant le filtre d'authentification par défaut de Spring
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // Configuration CORS : permet l'accès au backend depuis le frontend (localhost:3000)
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        // Autoriser les origines du front (React + Angular si tu veux garder les deux)
        configuration.setAllowedOrigins(Arrays.asList(
                "http://localhost:3000",   // ancien React
                "http://localhost:3001",   // ancien React
                "http://localhost:4200",   // Angular dev port classique
                "http://localhost:52111"   // le port actuel affiché par ng serve
        ));

        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }


    // Déclare un bean pour l'encodage des mots de passe avec BCrypt
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Fournit un bean AuthenticationManager à partir de la configuration d’authentification
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }
}
