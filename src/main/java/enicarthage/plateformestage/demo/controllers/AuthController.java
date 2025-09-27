package enicarthage.plateformestage.demo.controllers;

import enicarthage.plateformestage.demo.entities.Etudiant;
import enicarthage.plateformestage.demo.entities.User;
import enicarthage.plateformestage.demo.repositories.EtudiantRepository;
import enicarthage.plateformestage.demo.repositories.UserRepository;
import enicarthage.plateformestage.demo.security.JwtUtil;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@Log4j2
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:3000") // Autorise les requêtes CORS depuis le front-end
@RequiredArgsConstructor // Injecte automatiquement les dépendances via le constructeur
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final EtudiantRepository etudiantRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    // Endpoint pour la connexion
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest, HttpServletResponse response) {
        log.info("Tentative de connexion pour l'email: {}", loginRequest.getEmail());
        try {
            // Authentifie l'utilisateur avec ses identifiants
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword())
            );
            // Enregistre l'authentification dans le contexte de sécurité
            SecurityContextHolder.getContext().setAuthentication(authentication);

            // Génère un token JWT
            String jwt = jwtUtil.generateToken(loginRequest.getEmail());

            // Crée un cookie HttpOnly contenant le token
            Cookie cookie = new Cookie("token", jwt);
            cookie.setHttpOnly(true); // Empêche l'accès au cookie via JavaScript (sécurité)
            cookie.setSecure(true);   // Le cookie ne sera envoyé que via HTTPS
            cookie.setPath("/");      // Disponible pour toute l'application
            cookie.setMaxAge(60 * 60 * 24); // Expire après 24 heures

            // Ajoute le cookie à la réponse
            response.addCookie(cookie);

            log.info("Connexion réussie pour l'email: {}", loginRequest.getEmail());
            // Retourne le token au client
            return ResponseEntity.ok(new JwtResponse(jwt));
        } catch (Exception e) {
            log.error("Échec de la connexion pour l'email: {}, erreur: {}", loginRequest.getEmail(), e.getMessage());
            return ResponseEntity.status(401).body("Échec de l'authentification");
        }
    }

    // Endpoint pour l'inscription d'un utilisateur
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest registerRequest) {
        log.info("Tentative d'inscription pour l'email: {}", registerRequest.getEmail());

        // Vérifie si un utilisateur avec le même email existe déjà
        if (userRepository.findByEmail(registerRequest.getEmail()).isPresent()) {
            log.warn("Échec de l'inscription: email {} déjà utilisé", registerRequest.getEmail());
            return ResponseEntity.badRequest().body("Email déjà utilisé");
        }

        try {
            // Recherche l'étudiant correspondant à l'email fourni
            Etudiant etudiant = etudiantRepository.findByEmail(registerRequest.getEmail())
                    .orElseThrow(() -> new RuntimeException("Étudiant non trouvé avec cet email"));

            // Crée un nouvel utilisateur et encode son mot de passe
            User user = User.builder()
                    .email(registerRequest.getEmail())
                    .password(passwordEncoder.encode(registerRequest.getPassword()))
                    .etudiant(etudiant)
                    .build();

            // Sauvegarde l'utilisateur en base de données
            userRepository.save(user);

            log.info("Utilisateur créé avec succès pour l'email: {}", registerRequest.getEmail());
            return ResponseEntity.ok("Utilisateur créé avec succès");
        } catch (RuntimeException e) {
            log.error("Échec de l'inscription pour l'email: {}, erreur: {}", registerRequest.getEmail(), e.getMessage());
            return ResponseEntity.status(400).body("Erreur lors de l'inscription: " + e.getMessage());
        }
    }

    // Classe interne pour représenter la requête de connexion
    @Data
    static class LoginRequest {
        private String email;
        private String password;
    }

    // Classe interne pour représenter la requête d'inscription
    @Data
    static class RegisterRequest {
        private String email;
        private String password;
    }

    // Classe interne pour encapsuler la réponse contenant le token JWT
    @Data
    static class JwtResponse {
        private String token;

        public JwtResponse(String token) {
            this.token = token;
        }
    }
}
