package ku.restaurant.listener;

import ku.restaurant.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Component;

import java.time.Instant;

// Lab 5: accountability — log every successful and failed login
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
        User user = (User) event.getAuthentication().getPrincipal();
        logger.info(user.getUsername() + " has successfully logged in at " + Instant.now());

        // TODO(assignment-2): LEARNING.md Task 2 — log the ROLES of the person who just
        //   signed in (access-control logging). The roles are already on the Authentication
        //   object in this event. Use a {} placeholder, not string concatenation.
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
}
