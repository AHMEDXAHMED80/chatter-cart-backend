package dev.ahmed.nanoerp;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import java.security.Key;
import java.util.Date;
import java.util.concurrent.TimeUnit;
import java.util.UUID;

public class JwtUtil {

    // === Config ===
    private static final String ISSUER  = "chattercart";
    private static final long   ACCESS_TTL_MS = TimeUnit.MINUTES.toMillis(15);
    private static final long REFRESH_TTL_MS = TimeUnit.DAYS.toMillis(7);
    private static final long   CLOCK_SKEW_SEC = 60; // 60s grace
    private static final String ACCESS_AUD= "chattercart-access";
    private static final String REFRESH_AUD = "chattercart-refresh";

    private static final Key secretKey;

    // Build the parser once (thread-safe after build)
    private static final io.jsonwebtoken.JwtParser parser;

    // Preferred: inject a stable key from env/keystore
    static {
        // Example: export JWT_SECRET_B64 as a Base64 string (at least 256-bit for HS256)
        String b64 = System.getenv("JWT_SECRET_B64");
        if (b64 == null || b64.isEmpty()) {
            // Use default key for development (DO NOT use in production!)
            b64 = "dGVzdC1zZWNyZXQta2V5LWZvci1qd3QtdG9rZW4tc2lnbmluZy1hbmQtdmFsaWRhdGlvbi1tdXN0LWJlLXNlY3VyZQ==";
            System.out.println("WARNING: Using default JWT secret key. Set JWT_SECRET_B64 environment variable for production!");
        }
        secretKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(b64));
        parser = Jwts.parserBuilder()
            .setSigningKey(secretKey)
            .setAllowedClockSkewSeconds(CLOCK_SKEW_SEC)
            .requireIssuer(ISSUER)     // optional strict c hecks
            .build();
    }

    // If you prefer DI, add an overloaded constructor that takes Key

    /** Issue a short-lived access token with userId in 'sub'. */
    public static String generateAccessesToken(Long userId, String role) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .setId(UUID.randomUUID().toString())
                .setSubject(userId.toString())                 // stable subject
                .setIssuer(ISSUER)                             // who issued the token
                .setAudience(ACCESS_AUD) 
                .setIssuedAt(new Date(now))
                .setNotBefore(new Date(now - 5_000))                  // iat
                .setExpiration(new Date(now + ACCESS_TTL_MS))  // exp'
                .claim("type", "access")
                .claim("role", role)
                .signWith(secretKey, SignatureAlgorithm.HS256) // sign
                .compact();
    }

    public static String generateRefreshTokon(Long userId, String role){
        Long now = System.currentTimeMillis();
        return Jwts.builder()
        .setId(UUID.randomUUID().toString())
        .setSubject(userId.toString())
        .setIssuer(ISSUER)
        .setAudience(REFRESH_AUD)
        .setIssuedAt(new Date(now))
        .setNotBefore(new Date(now - 5_000))
        .setExpiration(new Date(now + REFRESH_TTL_MS))
        .claim("type", "refresh")
        .claim("role", role)
        .signWith(secretKey, SignatureAlgorithm.HS256)
        .compact();
    }

    /** Validate signature, format, and standard claims (exp, iss, aud). */
    public static boolean validateTokenAcessess(String token) {
        try {
            Claims c = getClaims(token);
            if("access".equals(c.get("type" , String.class)) && ACCESS_AUD.equals(c.getAudience())){
                return true;
            }
            return false;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

        public static boolean validateTokenRefresh(String token) {
        try {
            Claims c = getClaims(token);
            if("refresh".equals(c.get("type" , String.class)) && REFRESH_AUD.equals(c.getAudience())){
                return true;
            }
            return false;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    /** Extract the userId (stored in sub) after validation. */
    public static String extractId(String token) {
        return getClaims(token).getSubject();
    }

    // --- Internals ---
    private static Claims getClaims(String token) {
        // parseClaimsJws performs verification and returns claims if OK
        return parser.parseClaimsJws(token).getBody();
    }

    public static String extractRole(String token){
        return getClaims(token).get("role", String.class);
    }

    
}
