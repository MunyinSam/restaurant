package ku.restaurant.service;


import ku.restaurant.dto.SignupRequest;
import ku.restaurant.entity.User;
import ku.restaurant.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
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


   public void createUser(SignupRequest request) {
       // TODO(assignment-2): LEARNING.md Task 3 (optional) — throw EntityExistsException
       //   here when the username is taken, so the controller no longer needs its own
       //   if-check. GlobalExceptionHandler already maps EntityExistsException -> 400.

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
