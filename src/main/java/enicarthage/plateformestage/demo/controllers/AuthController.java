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
@CrossOrigin(origins = "http://localhost:3000")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final EtudiantRepository etudiantRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest, HttpServletResponse response) {
        log.info("Tentative de connexion pour l'email: {}", loginRequest.getEmail());
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword())
            );
            SecurityContextHolder.getContext().setAuthentication(authentication);
            String jwt = jwtUtil.generateToken(loginRequest.getEmail());

            // Créer un cookie HttpOnly pour stocker le token
            Cookie cookie = new Cookie("token", jwt);
            cookie.setHttpOnly(true);
            cookie.setSecure(true);
            cookie.setPath("/");
            cookie.setMaxAge(60 * 60 * 24);

            response.addCookie(cookie);

            log.info("Connexion réussie pour l'email: {}", loginRequest.getEmail());
            return ResponseEntity.ok(new JwtResponse(jwt));
        } catch (Exception e) {
            log.error("Échec de la connexion pour l'email: {}, erreur: {}", loginRequest.getEmail(), e.getMessage());
            return ResponseEntity.status(401).body("Échec de l'authentification");
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest registerRequest) {
        log.info("Tentative d'inscription pour l'email: {}", registerRequest.getEmail());
        if (userRepository.findByEmail(registerRequest.getEmail()).isPresent()) {
            log.warn("Échec de l'inscription: email {} déjà utilisé", registerRequest.getEmail());
            return ResponseEntity.badRequest().body("Email déjà utilisé");
        }

        try {
            Etudiant etudiant = etudiantRepository.findByEmail(registerRequest.getEmail())
                    .orElseThrow(() -> new RuntimeException("Étudiant non trouvé avec cet email"));

            User user = User.builder()
                    .email(registerRequest.getEmail())
                    .password(passwordEncoder.encode(registerRequest.getPassword()))
                    .etudiant(etudiant)
                    .build();

            userRepository.save(user);
            log.info("Utilisateur créé avec succès pour l'email: {}", registerRequest.getEmail());
            return ResponseEntity.ok("Utilisateur créé avec succès");
        } catch (RuntimeException e) {
            log.error("Échec de l'inscription pour l'email: {}, erreur: {}", registerRequest.getEmail(), e.getMessage());
            return ResponseEntity.status(400).body("Erreur lors de l'inscription: " + e.getMessage());
        }
    }

    @Data
    static class LoginRequest {
        private String email;
        private String password;
    }

    @Data
    static class RegisterRequest {
        private String email;
        private String password;
    }

    @Data
    static class JwtResponse {
        private String token;

        public JwtResponse(String token) {
            this.token = token;
        }
    }
}