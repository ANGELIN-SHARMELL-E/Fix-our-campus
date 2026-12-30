package com.example.fixourcampus.service;

import com.example.fixourcampus.dto.*;
import com.example.fixourcampus.entity.User;
import com.example.fixourcampus.entity.Role;
import com.example.fixourcampus.repository.UserRepository;
import com.example.fixourcampus.repository.DepartmentRepository;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.time.Instant;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;

    public AuthService(
            UserRepository userRepository,
            DepartmentRepository departmentRepository,
            PasswordEncoder passwordEncoder,
            JwtEncoder jwtEncoder
    ) {
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
    }

    @Transactional
    public User register(RegisterRequest request) {

        return createUser(
                request.name(),
                request.email(),
                request.password(),
                Role.STUDENT,
                null
        );
    }

    @Transactional
    public User createAccount(CreateAccountRequest request) {

        return createUser(
                request.name(),
                request.email(),
                request.password(),
                Role.valueOf(request.role()),
                request.departmentId()
        );
    }

    private User createUser(
            String name,
            String email,
            String password,
            Role role,
            Long departmentId
    ) {

        email = email.trim().toLowerCase(Locale.ROOT);

        if (userRepository.findByEmailIgnoreCase(email).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already registered"
            );
        }

        User user = new User();

        user.setName(name.trim());
        user.setEmail(email);
        user.setPassword(hashPassword(password));
        user.setRole(role);

        if (role == Role.STAFF) {

            if (departmentId == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Staff must have a department"
                );
            }

            user.setDepartment(
                    departmentRepository.findById(departmentId)
                            .orElseThrow(() ->
                                    new ResponseStatusException(
                                            HttpStatus.NOT_FOUND,
                                            "Department not found"
                                    )
                            )
            );

        } else if (departmentId != null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only staff can have a department"
            );
        }

        return userRepository.save(user);
    }

    public AuthResponse login(LoginRequest request) {

        User user = userRepository
                .findByEmailIgnoreCase(request.email().trim())
                .orElse(null);

        if (user == null
                || user.getPassword() == null
                || request.password()
                .getBytes(StandardCharsets.UTF_8).length > 72
                || !passwordEncoder.matches(
                request.password(),
                user.getPassword()
        )) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid email or password"
            );
        }

        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("fixourcampus")
                .subject(user.getId().toString())
                .issuedAt(now)
                .expiresAt(now.plusSeconds(1800))
                .build();

        JwsHeader header = JwsHeader
                .with(MacAlgorithm.HS256)
                .build();

        String token = jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims)
        ).getTokenValue();

        return new AuthResponse(token, user);
    }

    public User getCurrentUser(Long id) {

        return userRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "User not found"
                        )
                );
    }

    @Transactional
    public User setInitialPassword(Long id, String password) {

        User user = getCurrentUser(id);

        if (user.getPassword() != null) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Password already configured"
            );
        }

        user.setPassword(hashPassword(password));

        return userRepository.save(user);
    }

    private String hashPassword(String password) {

        if (password == null
                || password.isBlank()
                || password.length() < 8
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid password length"
            );
        }

        return passwordEncoder.encode(password);
    }
}