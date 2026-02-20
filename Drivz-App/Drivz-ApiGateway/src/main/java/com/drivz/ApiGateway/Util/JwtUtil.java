package com.drivz.ApiGateway.Util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Component
public class JwtUtil {

    @Value("${jwt-secret}")
    private String secret;
    

    public Claims extractAllPayload(String token){
        return Jwts
                .parser()
                .verifyWith(getKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();

    }

    // These functions for extractClaim from token
    public <T> T extractClaim(String token, Function<Claims,T> claimsTFunction){
        final Claims claims = extractAllPayload(token);
        return claimsTFunction.apply(claims);
    }

    public Date extractExpiration(String token){
        return extractClaim(token,Claims::getExpiration);
    }

    public String extractEmail(String token){
        return extractClaim(token,Claims::getSubject);
    }

    public String extractPhoneNo(String token){
        Claims claims = extractAllPayload(token);
        Object phoneNo = claims.get("phoneNo");
        return phoneNo.toString();
    }

    public Object extractPayload(String token, String payloadKey){
        // this method for fetch any of them passing object for key field

        return extractAllPayload(token).get(payloadKey); // this return based on object which object did you pass
    }

    // this method return true if token expired else false
    public boolean isTokenExpired(String token){
        return extractExpiration(token).before(new Date());
    }

    // Validate token using token and email with the help of above function
    public boolean validateToken(String token, String email){
        final String fetchEmailFromToken = extractEmail(token);
        return fetchEmailFromToken.equals(email) && !isTokenExpired(token);
    }


    private SecretKey getKey(){
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }


}
