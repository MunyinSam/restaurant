package ku.restaurant.security;


import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


@Component
public class JwtUtil {


   @Value("${jwt.secret}")
   private String jwtSecret;


   @Value("${jwt.expiration}")
   private int jwtExpirationMs;


   private SecretKey key;

   // Lab 8: token -> username. Usually kept in an in-memory store such as Redis.
   private final Map<String, String> tokenStore = new ConcurrentHashMap<>();


   // Initializes the key after the class is instantiated and 
   // the jwtSecret is injected, preventing the repeated creation
   // of the key and enhancing performance
   @PostConstruct
   public void init() {
       this.key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
   }
   // Generate JWT token
   public String generateToken(String username) {
       String token = Jwts.builder()
               .subject(username)
               .issuedAt(new Date())
               .expiration(new Date(System.currentTimeMillis() + jwtExpirationMs))
               .signWith(key, Jwts.SIG.HS256)
               .compact();
       tokenStore.put(token, username);
       return token;
   }

   // Lab 8: called on logout
   public void invalidateToken(String token) {
       tokenStore.remove(token);
   }
   // Get username from JWT token
   public String getUsernameFromToken(String token) {
       return Jwts.parser()
               .verifyWith(key).build()
               .parseSignedClaims(token)
               .getPayload().getSubject();
   }
   // Validate JWT token.
   // Assignment 2: no try/catch here any more. Expired, malformed, badly signed or
   // unsupported tokens throw a JwtException subclass, which the auth filter forwards
   // to GlobalExceptionHandler (-> 401).
   public boolean validateJwtToken(String token) {
       Jwts.parser()
               .verifyWith(key).build()
               .parseSignedClaims(token);

       // Signed and unexpired, but logged out (or issued before a restart)
       if (!tokenStore.containsKey(token))
           throw new JwtException("Token has been revoked");
       return true;
   }
}

