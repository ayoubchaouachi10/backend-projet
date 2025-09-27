package enicarthage.plateformestage.demo.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Component // Indique que cette classe est un composant Spring injectable
public class JwtUtil {

    // Clé secrète utilisée pour signer et vérifier les JWT (à sécuriser et stocker ailleurs en production)
    private final String SECRET_KEY = "your_secret_key_1234567890";

    // Durée de validité du token : ici 10 heures
    private final long EXPIRATION_TIME = 1000 * 60 * 60 * 10;

    // Extrait l'email (subject) contenu dans le token JWT
    public String extractEmail(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    // Extrait la date d'expiration du token
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    // Extrait un champ (claim) spécifique du token à l'aide d'une fonction
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    // Récupère tous les champs (claims) du token en le vérifiant avec la clé secrète
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .setSigningKey(SECRET_KEY)
                .parseClaimsJws(token)
                .getBody();
    }

    // Vérifie si le token est expiré en comparant sa date d'expiration avec la date actuelle
    private Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    // Génère un token JWT avec l'email comme "subject"
    public String generateToken(String email) {
        Map<String, Object> claims = new HashMap<>();
        return createToken(claims, email);
    }

    // Crée le token JWT en définissant les informations de base (sujet, date, expiration, signature)
    private String createToken(Map<String, Object> claims, String subject) {
        return Jwts.builder()
                .setClaims(claims) // Informations personnalisées
                .setSubject(subject) // Utilisateur ou email
                .setIssuedAt(new Date(System.currentTimeMillis())) // Date de création du token
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME)) // Date d’expiration
                .signWith(SignatureAlgorithm.HS256, SECRET_KEY) // Signature avec clé secrète
                .compact(); // Compacte et retourne le token
    }

    // Valide que le token appartient à l'utilisateur et qu'il n'est pas expiré
    public Boolean validateToken(String token, String email) {
        final String extractedEmail = extractEmail(token);
        return (extractedEmail.equals(email) && !isTokenExpired(token));
    }
}
