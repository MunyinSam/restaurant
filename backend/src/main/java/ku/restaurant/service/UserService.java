package ku.restaurant.service;


import jakarta.persistence.EntityExistsException;
import ku.restaurant.dto.SignupRequest;
import ku.restaurant.entity.User;
import ku.restaurant.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


import java.time.Instant;


@Service
public class UserService {
   private UserRepository userRepository;
   private PasswordEncoder encoder;


   @Autowired
   public UserService(UserRepository userRepository,
                      PasswordEncoder encoder) {

       this.userRepository = userRepository;
       this.encoder = encoder;
   }

   public boolean userExists(String username) {
       return userRepository.existsByUsername(username);
   }


   public User getUserByUsername(String username) {
       User user = userRepository.findByUsername(username);
       if (user == null)
           throw new UsernameNotFoundException("User not found: " + username);
       return user;
   }


   public void createUser(SignupRequest request) {
       // Assignment 2: GlobalExceptionHandler maps EntityExistsException -> 400
       if (userExists(request.getUsername()))
           throw new EntityExistsException("Username is already taken");

       User dao = new User();
       dao.setUsername(request.getUsername());
       dao.setPassword(encoder.encode(request.getPassword()));
       dao.setName(request.getName());
       dao.setRole("ROLE_USER");
       dao.setProvider("LOCAL");
       dao.setCreatedAt(Instant.now());

       userRepository.save(dao);
   }

   // Lab 9: first Google login creates the account; email is the username
   public User findOrCreateGoogleUser(String email, String name) {
       User user = userRepository.findByUsername(email);
       if (user == null) {
           User dao = new User();
           dao.setUsername(email);
           dao.setName(name);
           // Spring's User needs a non-empty password; never used for Google logins
           dao.setPassword(encoder.encode("NO_PASSWORD"));
           dao.setRole("ROLE_USER");
           dao.setProvider("GOOGLE");
           dao.setCreatedAt(Instant.now());
           user = userRepository.save(dao);
       }
       return user;
   }
}
