package com.drivz.authservice.controllers;


import com.drivz.authservice.dtos.AuthRequestDto;
import com.drivz.authservice.dtos.PassengerDto;
import com.drivz.authservice.dtos.PassengerSingUpRequestDto;
import com.drivz.authservice.services.AuthService;
import com.drivz.authservice.services.JwtService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.protocol.ResponseServer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    @Value("${cookies-expiry}")
    private int cookiesExpiry;

    private final AuthService authService;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthController(AuthService authService, AuthenticationManager authenticationManager, JwtService jwtService) {
        this.authService = authService;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @PostMapping("/signup/passenger")
    public ResponseEntity<PassengerDto> signUp(@RequestBody PassengerSingUpRequestDto passengerSingupRequestDto) {
        System.out.println("this is signup ");
        try{
            PassengerDto savedResponse = authService.signupPassenger(passengerSingupRequestDto);
            return new ResponseEntity<>(savedResponse, HttpStatus.CREATED);
        }catch (Exception e){
            log.error(e.getMessage());
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        
       
    }

    @PostMapping("/signin/passenger")
    public ResponseEntity<?> signIn(@RequestBody AuthRequestDto authRequestDto, HttpServletRequest request, HttpServletResponse response) {

        Authentication authentication = authenticationManager
                .authenticate(new UsernamePasswordAuthenticationToken(
                        authRequestDto.getEmail(),
                        authRequestDto.getPassword()));

        if (authentication.isAuthenticated()) {
            String jwtToken = jwtService.createToken(authRequestDto.getEmail());
            ResponseCookie cookie = ResponseCookie.from("ACCESS_TOKEN", jwtToken)
                    .httpOnly(true)
                    .secure(false)
                    .path("/")
                    .maxAge(cookiesExpiry)
                    .build();
            response.setHeader(HttpHeaders.SET_COOKIE, cookie.toString());
            response.setHeader("custom", "123456");
            return new ResponseEntity<>(jwtToken, HttpStatus.OK);
        }

        return new ResponseEntity<>("Authentication not successful ", HttpStatus.OK);
    }

    @GetMapping("/validate")
    public ResponseEntity<?> validateToken(HttpServletRequest request) {

        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return ResponseEntity.badRequest().body("No cookies found");
        }

        String jwtToken = null;

        for (Cookie c : cookies) {
            if ("ACCESS_TOKEN".equals(c.getName())) {
                jwtToken = c.getValue();
                break;
            }
        }

        if (jwtToken == null) {
            return ResponseEntity.status(401).body("JWT token cookie missing");
        }

        try {
            String email = jwtService.extractEmail(jwtToken);
            
            boolean valid = jwtService.validateToken(jwtToken,email);
            
            if(valid){
                return ResponseEntity.ok("Token is valid");
            }
            return ResponseEntity.status(403).body("Token expired or Invalid");
        }
        catch (Exception e){
            return ResponseEntity.status(403).body("Invalid JWT Token");
        }
    
    }
}
