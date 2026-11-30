package com.university.iam.service;

import com.university.iam.model.Role;
import com.university.iam.model.User;
import com.university.iam.repository.UserRepository;
import com.university.iam.security.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public String register(String username, String password, Role role) {
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("Бұл пайдаланушы аты бос емес!");
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role != null ? role : Role.ROLE_STUDENT);
        userRepository.save(user);
        return "Тіркелу сәтті өтті!";
    }

    public String login(String username, String password) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Пайдаланушы табылмады!"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Құпиясөз қате!");
        }
        return jwtUtil.generateToken(user.getUsername(), user.getRole().name());
    }
}
