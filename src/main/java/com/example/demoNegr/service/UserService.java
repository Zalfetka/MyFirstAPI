package com.example.demoNegr.service;

import com.example.demoNegr.exception.UserNotFoundException;
import com.example.demoNegr.model.User;
import com.example.demoNegr.repository.UserRepo;
import com.example.demoNegr.security.BearerTokenGenerator;
import lombok.AllArgsConstructor;
import lombok.NonNull;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@AllArgsConstructor
@Service
public class UserService implements UserDetailsService {

    private final UserRepo userRepo;
    private final BearerTokenGenerator tokenGenerator;

    public User getOne(Long id) throws UserNotFoundException {
        return userRepo.findById(id)
                .map(User::toModel)
                .orElseThrow(() -> new UserNotFoundException("Пользователь с id=" + id + " не найден"));
    }

    @NonNull
    @Override
    public UserDetails loadUserByUsername(@NonNull String username) throws UsernameNotFoundException {
        return userRepo.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));
    }

    public Long delete(Long id) {
        userRepo.deleteById (id);
        return id;
    }

    public String authenticateUser (String username, String password) {
        return tokenGenerator.generateToken(username);
    }

    public boolean validateUserToken (String token) {
        return tokenGenerator.validateToken(token);
    }
}
