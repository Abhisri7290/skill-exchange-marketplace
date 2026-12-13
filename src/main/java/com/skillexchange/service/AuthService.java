
package com.skillexchange.service;

import com.skillexchange.dto.LoginResponse;
import com.skillexchange.dto.RegisterRequest;
import com.skillexchange.entity.Role;
import com.skillexchange.entity.User;
import com.skillexchange.repository.UserRepository;
import com.skillexchange.security.JwtService;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

        private final UserRepository userRepository;
        private final PasswordEncoder passwordEncoder;
        private final JwtService jwtService;

        public AuthService(
                        UserRepository userRepository,
                        PasswordEncoder passwordEncoder,
                        JwtService jwtService) {
                this.userRepository = userRepository;
                this.passwordEncoder = passwordEncoder;
                this.jwtService = jwtService;
        }

        public User register(RegisterRequest request) {
                String email = request.getEmail().trim().toLowerCase();

                if (userRepository.existsByEmail(email)) {
                        throw new IllegalArgumentException(
                                        "Email is already registered");
                }

                User user = new User();
                user.setFullName(request.getFullName().trim());
                user.setEmail(email);
                user.setPasswordHash(
                                passwordEncoder.encode(request.getPassword()));
                Role requestedRole = request.getRole();

                if (requestedRole == Role.ADMIN) {
                        throw new IllegalArgumentException(
                                        "Admin role cannot be assigned during registration");
                }

                user.setRole(
                                requestedRole == null ? Role.CUSTOMER : requestedRole);

                return userRepository.save(user);
        }

        public LoginResponse login(String email, String password) {
                User user = userRepository.findByEmail(
                                email.trim().toLowerCase())
                                .orElseThrow(() -> new IllegalArgumentException(
                                                "Invalid email or password"));

                if (!passwordEncoder.matches(
                                password, user.getPasswordHash())) {
                        throw new IllegalArgumentException(
                                        "Invalid email or password");
                }

                String token = jwtService.generateToken(user.getEmail());

                return new LoginResponse(
                                token,
                                "Bearer",
                                user.getId(),
                                user.getEmail(),
                                user.getFullName(),
                                user.getRole());
        }

        public User getCurrentUser(String email) {
                return userRepository.findByEmail(email)
                                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        }

}
