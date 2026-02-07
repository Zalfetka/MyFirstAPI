package com.example.demoNegr.service;

import com.example.demoNegr.entity.UserEntity;
import com.example.demoNegr.exception.UserAlreadyExistException;
import com.example.demoNegr.repository.UserRepo;
import org.springframework.security.authentication.AuthenticationManager;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
@AllArgsConstructor
public class AuthService {

    private final TokenCacheService tokenCacheService;
    private final AuthenticationManager authenticationManager;
    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;

    private Map <String, Object> generaleAuthResponse(String username) {
        Optional<UserEntity> user = Optional.ofNullable(userRepo.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found" + username)));

        String token = tokenCacheService.getOrCreateToken(username);

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("tokenType", "Bearer");
        response.put("username", username);
        response.put("user", user.map(UserEntity::getId).orElse(null));
        response.put("message", "Authentication successful");

        return response;
    }

    public Map <String, Object> authenticate(String userName, String password) {
        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(userName, password));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        log.info("Login attempt for user: {}", userName);

        return generaleAuthResponse(userName);
    }

    public Map <String, Object> register (String username, String password) throws UserAlreadyExistException {
        log.info("Registration attempt for user: {}", username);

        if (userRepo.findByUsername(username).isPresent()) {
            throw new UserAlreadyExistException ("Пользователь с таким именем уже создан");
        }
        UserEntity user = new UserEntity ();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        userRepo.save(user);
        log.info("User registered successfully: {}", username);

        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(username, password));
        SecurityContextHolder.getContext().setAuthentication(authentication);

        return generaleAuthResponse(username);
    }

    public Optional<UserEntity> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            String username = authentication.getName();
            return userRepo.findByUsername(username);
        }
        return Optional.empty();
    }


}
