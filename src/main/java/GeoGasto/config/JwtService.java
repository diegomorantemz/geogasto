package GeoGasto.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.function.Function;

@Service
public class JwtService {

    private static final String TOKEN_VERSION_CLAIM = "tv";

    @Value("${jwt.secret}")
    private String secretKey;

    @Value("${jwt.expiration}")
    private long jwtExpiration;

    private SecretKey signInKey;

    @PostConstruct
    void init() {
        byte[] rawBytes = secretKey.getBytes(StandardCharsets.UTF_8);
        byte[] decodedBytes = null;
        try {
            // Si el secreto fue generado con `openssl rand -base64 48`, se decodifica.
            decodedBytes = Decoders.BASE64.decode(secretKey);
        } catch (RuntimeException ignored) {
            // No es base64: se usa tal cual.
        }

        // Preferimos la interpretación que produzca una clave de al menos 256 bits.
        byte[] keyBytes = decodedBytes != null && decodedBytes.length >= 32
                ? decodedBytes
                : rawBytes;

        if (keyBytes.length < 32) {
            throw new IllegalStateException(
                    "JWT_SECRET debe tener al menos 256 bits (32 bytes). " +
                            "Genera uno con: openssl rand -base64 48");
        }

        this.signInKey = Keys.hmacShaKeyFor(keyBytes);
    }

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    public String generateToken(String username, int tokenVersion) {
        return Jwts.builder()
                .subject(username)
                .claim(TOKEN_VERSION_CLAIM, tokenVersion)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + jwtExpiration))
                .signWith(signInKey)
                .compact();
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        if (!username.equalsIgnoreCase(userDetails.getUsername()) || isTokenExpired(token)) {
            return false;
        }
        if (!(userDetails instanceof AppUserDetails appUser)) {
            return false;
        }
        Integer tokenVersion = extractClaim(token, claims -> claims.get(TOKEN_VERSION_CLAIM, Integer.class));
        return tokenVersion != null && tokenVersion == appUser.getTokenVersion();
    }

    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(signInKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
