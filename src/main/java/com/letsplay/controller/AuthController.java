package com.letsplay.controller;
import com.letsplay.dto.*;
import com.letsplay.entity.User;
import com.letsplay.repository.UserRepository;
import com.letsplay.security.JwtUtils;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    @Autowired
    public AuthController(AuthenticationManager am, UserRepository ur, PasswordEncoder pe, JwtUtils ju) {
        this.authenticationManager = am; this.userRepository = ur; this.passwordEncoder = pe; this.jwtUtils = ju;
    }
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody UserRegisterDto dto) {
        if (userRepository.existsByEmail(dto.email())) return ResponseEntity.badRequest().body("Email exists");
        User user = new User();
        user.setName(dto.name());
        user.setEmail(dto.email());
        user.setPassword(passwordEncoder.encode(dto.password()));
        user.setRole("admin".equalsIgnoreCase(dto.role()) ? "ROLE_ADMIN" : "ROLE_USER");
        userRepository.save(user);
        return ResponseEntity.ok("Registered");
    }
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest request) {
        Authentication auth = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        String role = auth.getAuthorities().iterator().next().getAuthority();
        return ResponseEntity.ok(new AuthResponse(jwtUtils.generateToken(request.email(), role)));
    }
}
