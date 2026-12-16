package ku.restaurant.security;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authorization.AuthorizationEventPublisher;
import org.springframework.security.authorization.SpringAuthorizationEventPublisher;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;


@Configuration
public class SecurityConfig {

   // Lab 8: __Host- prefix => cookie must be Secure, Path=/, and no Domain (OWASP ASVS 3.3.3)
   public static final String AUTH_COOKIE_NAME = "__Host-token";

   private UnauthorizedEntryPointJwt unauthorizedHandler;


   @Autowired
   public SecurityConfig(UnauthorizedEntryPointJwt unauthorizedHandler) {
       this.unauthorizedHandler = unauthorizedHandler;
   }


   // Lab 2 bearer-token filter — kept for reference, no longer added to the chain (Lab 8)
   @Bean
   public JwtAuthFilter authenticationJwtTokenFilter() {
       return new JwtAuthFilter();
   }

   // Lab 8: reads the JWT from the HttpOnly cookie
   @Bean
   public JwtCookieAuthFilter authenticationJwtCookieFilter() {
       return new JwtCookieAuthFilter();
   }


   @Bean
   public AuthenticationManager authenticationManager(
           AuthenticationConfiguration authenticationConfiguration
   ) throws Exception {
       return authenticationConfiguration.getAuthenticationManager();
   }


   @Bean
   public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
       http
         // Lab 8: use the CorsFilter bean from CorsConfig
         .cors(Customizer.withDefaults())

         // Disable CSRF (not needed for stateless JWT; cookie is SameSite=Strict)
         .csrf(csrf -> csrf.disable())

         // Set session management to stateless
         .sessionManagement(sessionMnt ->
               sessionMnt.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
         )

         // Set unauthorized requests exception handler
         .exceptionHandling(exceptionHandling ->
               exceptionHandling.authenticationEntryPoint(unauthorizedHandler)
         )

         // Set permissions on endpoints
         .authorizeHttpRequests(authorizeRequests ->
            authorizeRequests
                // Our public endpoints
                .requestMatchers("/api/auth/**").permitAll()

                // Spring forwards 403s to /error; without this the 403 turns into a 401
                .requestMatchers("/error").permitAll()

                // Lab 3: role-based endpoints
                .requestMatchers(HttpMethod.GET, "/api/restaurants/**")
                    .hasAnyAuthority("ROLE_USER", "ROLE_ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/restaurants")
                    .hasAnyAuthority("ROLE_ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/restaurants")
                    .hasAnyAuthority("ROLE_ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/restaurants/**")
                    .hasAnyAuthority("ROLE_ADMIN")
                .requestMatchers("/admin/**").hasAuthority("ROLE_ADMIN")

                // All other endpoints require authentication
                .anyRequest().authenticated()
         );

       // Lab 8: cookie filter replaces the bearer-token filter
       http.addFilterBefore(authenticationJwtCookieFilter(),
                            UsernamePasswordAuthenticationFilter.class);
       return http.build();
   }


   // Assignment 2: publish AuthorizationDeniedEvent so refused requests get logged
   // (AuthenticationEventListener.onAccessDenied)
   @Bean
   public AuthorizationEventPublisher authorizationEventPublisher(
           ApplicationEventPublisher publisher) {
       return new SpringAuthorizationEventPublisher(publisher);
   }


   @Bean
   public PasswordEncoder passwordEncoder() {
       return new BCryptPasswordEncoder();
   }


   @Bean
   public WebSecurityCustomizer webSecurityCustomizer() {
       return (web) -> web.ignoring()
               .requestMatchers("/h2-console/**");
   }
}
