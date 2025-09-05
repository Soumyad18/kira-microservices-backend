package com.kira.customerService.controller;



import com.kira.customerService.data.dto.AuthRequest;
import com.kira.customerService.data.dto.AuthResponse;
import com.kira.customerService.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/login")
    public AuthResponse login(@RequestBody AuthRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String role = authentication.getAuthorities().iterator().next().getAuthority();
        String email=request.getEmail();
        String token = jwtUtil.generateToken(email,role);
        return new AuthResponse(token);
    }

    @GetMapping("/hello")
    public String hello() {
        return "Hello, " + SecurityContextHolder.getContext().getAuthentication().getName() + "!";
    }
}
