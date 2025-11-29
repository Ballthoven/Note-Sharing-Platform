package com.example.Student_Note_Sharing_Project.driver;

import com.example.Student_Note_Sharing_Project.model.Role;
import com.example.Student_Note_Sharing_Project.model.User;
import com.example.Student_Note_Sharing_Project.repository.UserRepository;
import com.example.Student_Note_Sharing_Project.security.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthDriver {

    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Autowired
    UserRepository userRepository;

    @Autowired
    JwtUtils jwtUtils;

    @PostMapping("/register")
    public String registerUser(@RequestBody RegisterRequest req) {
        if (userRepository.existsByUsername(req.username))
            return "Username has been Used Maybe Try Another One Einstein";
        User user = User.builder()
                .username(req.username)
                .email(req.email)
                .password(passwordEncoder.encode(req.password))
                .role(Role.ROLE_USER).build();
        userRepository.save(user);
        return "User registered successfully";
    }

    @PostMapping("/login")
    public String authenticateUser(@RequestBody LoginRequest req) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(req.username, req.password)
            );
            SecurityContextHolder.getContext().setAuthentication(authentication);
            return jwtUtils.generateJwtToken(authentication);
        }
        catch (BadCredentialsException e) {
            throw new RuntimeException("Invalid Password, you're dull and you went to put a hard password now you don't remember lol");
        }
        catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Something went wrong" );
        }
    }
    static class RegisterRequest {
        public String username;
        public String password;
        public String email;
    }
    static class LoginRequest {
        public String username;
        public String password;
    }
}
