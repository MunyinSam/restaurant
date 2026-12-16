package ku.restaurant.listener;

import jakarta.servlet.http.HttpServletRequest;
import ku.restaurant.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.authorization.event.AuthorizationDeniedEvent;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

// Lab 5: accountability — log every successful and failed login
// Assignment 2: access-control logging — the roles of whoever signs in, and every
// request that was refused because of the caller's roles
@Component
public class AuthenticationEventListener {

    Logger logger = LoggerFactory.getLogger(AuthenticationEventListener.class);

    private UserService userService;

    @Autowired
    public AuthenticationEventListener(UserService userService) {
        this.userService = userService;
    }

    @EventListener
    public void onSuccess(AuthenticationSuccessEvent event) {
        Authentication auth = event.getAuthentication();
        logger.info("{} has successfully logged in at {} with roles {}",
                auth.getName(), Instant.now(), roles(auth));
    }

    @EventListener
    public void onFailure(AuthenticationFailureBadCredentialsEvent event) {
        String username = (String) event.getAuthentication().getPrincipal();

        // Generic message to the user, detailed reason in the log
        if (userService.userExists(username))
            logger.warn("Failed login attempt [incorrect PASSWORD]");
        else
            logger.warn("Failed login attempt [incorrect USERNAME]");
    }

    // Published by the AuthorizationEventPublisher bean in SecurityConfig
    @EventListener
    public void onAccessDenied(AuthorizationDeniedEvent<?> event) {
        Authentication auth = event.getAuthentication().get();
        String target = (event.getObject() instanceof HttpServletRequest request)
                ? request.getMethod() + " " + request.getRequestURI()
                : String.valueOf(event.getObject());

        logger.warn("Access denied: {} with roles {} tried {}",
                auth == null ? "anonymous" : auth.getName(), roles(auth), target);
    }

    private List<String> roles(Authentication auth) {
        if (auth == null) return List.of();
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> a.startsWith("ROLE_"))   // skip e.g. FACTOR_PASSWORD
                .toList();
    }
}
