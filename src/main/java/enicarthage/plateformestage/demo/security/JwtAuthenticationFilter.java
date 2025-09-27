package enicarthage.plateformestage.demo.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import lombok.extern.log4j.Log4j2;

@Log4j2 // Pour activer les logs avec Log4j2
@Component // Permet à Spring de détecter ce filtre comme un composant à injecter
@RequiredArgsConstructor // Génère un constructeur avec tous les champs `final` (ici jwtUtil et userDetailsService)
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil; // Utilitaire pour manipuler les JWT
    private final UserDetailsService userDetailsService; // Service qui permet de charger les utilisateurs depuis la base

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // Récupération de l'en-tête Authorization (s'il existe)
        String authHeader = request.getHeader("Authorization");
        String token = null;
        String email = null;

        log.debug("Auth Header: {}", authHeader); // Affiche l'en-tête Authorization

        // Vérifie que l'en-tête commence bien par "Bearer " (convention JWT)
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            // Récupère uniquement le token (en supprimant le préfixe "Bearer ")
            token = authHeader.substring(7);
            log.debug("Token: {}", token);
            try {
                // Extrait l'email (subject) à partir du token
                email = jwtUtil.extractEmail(token);
                log.debug("Email extrait: {}", email);
            } catch (Exception e) {
                log.error("Erreur lors de l'extraction du token: {}", e.getMessage());
            }
        }

        // Si l'email a été extrait avec succès et que l'utilisateur n'est pas encore authentifié
        if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            // Charge les détails de l'utilisateur (depuis la base ou un service mémoire)
            UserDetails userDetails = userDetailsService.loadUserByUsername(email);

            // Vérifie que le token est valide pour cet utilisateur
            if (jwtUtil.validateToken(token, userDetails.getUsername())) {
                // Crée un objet d'authentification avec les détails de l'utilisateur
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities());

                // Associe les détails liés à la requête HTTP (comme IP, session, etc.)
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                // Définit l'utilisateur authentifié dans le contexte de sécurité de Spring
                SecurityContextHolder.getContext().setAuthentication(authToken);
            } else {
                log.warn("Token invalide pour l'email: {}", email);
            }
        }

        // Continue le traitement de la requête
        filterChain.doFilter(request, response);
    }
}
