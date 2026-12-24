package com.krikbuzz.krikbuzz.auth;


import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    record Signup(@NotBlank @Email String email,
                  @NotBlank @Size(min = 6, max = 72) String password,
                  @NotBlank String name) {}
    record Login(@NotBlank String email, @NotBlank String password) {}

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthController(UserRepository users, PasswordEncoder encoder, JwtService jwt) {
        this.users = users;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    @PostMapping("/signup")
    public Map<String, Object> signup(@Valid @RequestBody Signup body) {
        String email = body.email().toLowerCase();
        if (users.findByEmail(email).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already used");
        User user = new User();
        user.email = email;
        user.name = body.name();
        user.passwordHash = encoder.encode(body.password());
        return response(users.save(user));
    }

    @PostMapping("/login")
    public Map<String, Object> login(@Valid @RequestBody Login body) {
        User user = users.findByEmail(body.email().toLowerCase())
                .filter(u -> encoder.matches(body.password(), u.passwordHash))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Wrong email or password"));
        return response(user);
    }

    private Map<String, Object> response(User u) {
        return Map.of("token", jwt.create(u), "user",
                Map.of("id", u.id, "email", u.email, "name", u.name, "role", u.role));
    }
}