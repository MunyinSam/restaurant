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
   // Validate JWT token
   // TODO(assignment-2): LEARNING.md Task 1 — stop catching here. Let the JWT exceptions
   //   propagate and handle them in GlobalExceptionHandler instead of System.out.println.
   //   (Optional Task 5: also reject tokens that are no longer in tokenStore.)
   public boolean validateJwtToken(String token) {
       try {
           Jwts.parser()
                   .verifyWith(key).build()
                   .parseSignedClaims(token);
           return true;
       } catch (SecurityException e) {
           System.out.println("Invalid JWT signature: " + e.getMessage());
       } catch (MalformedJwtException e) {
           System.out.println("Invalid JWT token: " + e.getMessage());
       } catch (ExpiredJwtException e) {
           System.out.println("JWT token is expired: " + e.getMessage());
       } catch (UnsupportedJwtException e) {
           System.out.println("JWT token is unsupported: " + e.getMessage());
       } catch (IllegalArgumentException e) {
           System.out.println("JWT claims string is empty: " + e.getMessage());
       }
       return false;
   }
}

