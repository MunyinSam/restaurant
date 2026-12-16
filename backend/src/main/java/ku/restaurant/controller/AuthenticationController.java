package ku.restaurant.controller;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import ku.restaurant.dto.GoogleAuthRequest;
import ku.restaurant.dto.LoginRequest;
import ku.restaurant.dto.SignupRequest;
import ku.restaurant.dto.UserInfoResponse;
import ku.restaurant.entity.User;
import ku.restaurant.security.JwtUtil;
import ku.restaurant.security.SecurityConfig;
import ku.restaurant.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Collections;
import java.util.Map;


@RestController
@RequestMapping("/api/auth")
public class AuthenticationController {

   Logger logger = LoggerFactory.getLogger(AuthenticationController.class);

   private UserService userService;
   private AuthenticationManager authenticationManager;
   private JwtUtil jwtUtils;

   @Value("${google.clientId}")
   private String googleClientId;

   @Autowired
   public AuthenticationController(UserService userService,
         AuthenticationManager authenticationManager, JwtUtil jwtUtils) {
      this.userService = userService;
      this.authenticationManager = authenticationManager;
      this.jwtUtils = jwtUtils;
   }


   // Lab 8: the JWT goes into an HttpOnly cookie instead of the response body
   @PostMapping("/login")
   public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest request) {

       Authentication authentication = authenticationManager.authenticate(
               new UsernamePasswordAuthenticationToken(
                       request.getUsername(),
                       request.getPassword()
               )
       );
       UserDetails userDetails = (UserDetails) authentication.getPrincipal();

       String token = jwtUtils.generateToken(userDetails.getUsername());

       return ResponseEntity.ok()
               .header(HttpHeaders.SET_COOKIE, authCookie(token).toString())
               .body(Map.of("message", "Successfully logged in"));
   }


   @PostMapping("/signup")
   public ResponseEntity<String> registerUser(@Valid @RequestBody SignupRequest request) {
       // TODO(assignment-2): LEARNING.md Task 3 (optional) — once UserService.createUser
       //   throws EntityExistsException, delete this if-check.
       if (userService.userExists(request.getUsername()))
           return new ResponseEntity<>("Error: Username is already taken!",
                                       HttpStatus.BAD_REQUEST);

       userService.createUser(request);
       return ResponseEntity.ok("User registered successfully!");
   }


   // Lab 9: verify the Google ID token, then issue OUR usual JWT cookie
   @PostMapping("/google")
   public ResponseEntity<?> loginWithGoogle(@RequestBody GoogleAuthRequest request)
           throws Exception {

       GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(
               new NetHttpTransport(),
               new GsonFactory()
       ).setAudience(Collections.singletonList(googleClientId))
        .build();

       GoogleIdToken idToken;
       try {
           idToken = verifier.verify(request.getCredential());
       } catch (IllegalArgumentException e) {
           // not even a JWT (e.g. "abc"); treat it like a failed verification
           idToken = null;
       }

       if (idToken == null) {
           return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token");
       }

       String email = idToken.getPayload().getEmail();
       String name = (String) idToken.getPayload().get("name");

       User user = userService.findOrCreateGoogleUser(email, name);
       String token = jwtUtils.generateToken(user.getUsername());

       // Google sign-in skips AuthenticationManager, so no AuthenticationSuccessEvent
       // fires; log the roles here instead (Assignment 2)
       logger.info("{} has successfully logged in with Google at {} with roles [{}]",
               user.getUsername(), Instant.now(), user.getRole());

       return ResponseEntity.ok()
               .header(HttpHeaders.SET_COOKIE, authCookie(token).toString())
               .body(Map.of("message", "Successfully logged in using Google"));
   }


   // Lab 8: the frontend can't read the HttpOnly cookie, so it asks the API who it is
   @GetMapping("/me")
   public ResponseEntity<?> me(HttpServletRequest request) {
       String token = extractTokenFromCookie(request);
       if (token == null) {
           return ResponseEntity.status(401).body("No auth token");
       }

       String username = jwtUtils.getUsernameFromToken(token);
       if (username == null) {
           return ResponseEntity.status(401).body("Invalid token");
       }

       // TODO(assignment-2): LEARNING.md Task 4 — also return the user's role.
       //   Look the user up by username and pass the role into UserInfoResponse.
       return ResponseEntity.ok(new UserInfoResponse(username));
   }


   // Lab 8: logout = forget the token + expire the cookie
   @PostMapping("/logout")
   public ResponseEntity<?> logout(HttpServletRequest request, HttpServletResponse response) {
       String token = extractTokenFromCookie(request);

       if (token != null)
           jwtUtils.invalidateToken(token);

       ResponseCookie cleared = ResponseCookie.from(SecurityConfig.AUTH_COOKIE_NAME, "")
               .httpOnly(true)
               .secure(true)
               .path("/")
               .maxAge(0)              // expires immediately
               .sameSite("None")
               .build();

       response.addHeader(HttpHeaders.SET_COOKIE, cleared.toString());
       return ResponseEntity.ok("Logged out");
   }


   private ResponseCookie authCookie(String token) {
       return ResponseCookie.from(SecurityConfig.AUTH_COOKIE_NAME, token)
               .httpOnly(true)         // JavaScript cannot read the cookie
               .secure(true)           // HTTPS only
               .path("/")
               .maxAge(60 * 60)        // 1 hour
               .sameSite("Strict")
               .build();
   }

   private String extractTokenFromCookie(HttpServletRequest request) {
       if (request.getCookies() == null) return null;

       for (Cookie cookie : request.getCookies()) {
           if (SecurityConfig.AUTH_COOKIE_NAME.equals(cookie.getName())) {
               return cookie.getValue();
           }
       }
       return null;
   }
}
