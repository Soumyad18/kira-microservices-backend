//package com.example.kira.paymentservice.util;
//
//import io.jsonwebtoken.Claims;
//import io.jsonwebtoken.Jwts;
//import io.jsonwebtoken.security.Keys;
//import org.springframework.stereotype.Component;
//
//import javax.crypto.SecretKey;
//import java.util.Date;
//
//@Component
//public class JWTUtil {
//    private final String secretKey = "secretKey-1234567890987754214561718266874136451876452";
//    private final SecretKey key = Keys.hmacShaKeyFor(secretKey.getBytes());
//
//
//    private Claims getClaims(String token) {
//        return Jwts.parserBuilder()
//                .setSigningKey(key)
//                .build()
//                .parseClaimsJws(token)
//                .getBody();
//    }
//
//    public Boolean validateToken(String token) {
//        return !isTokenExpired(token);
//    }
//
//    public boolean isTokenExpired(String token) {
//        return getClaims(token).getExpiration().before(new Date());
//    }
//}
//
