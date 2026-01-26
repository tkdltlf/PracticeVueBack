package jsw.com;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Base64;
import java.util.Date;
import java.util.Map;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secretKey;

    @Value("${jwt.access-token-exp-min}")
    private int TOKEN_TIME;

    private Key key;
    private final SignatureAlgorithm signatureAlgorithm = SignatureAlgorithm.HS256;

    @PostConstruct
    public void init() {
        byte[] bytes = Base64.getDecoder().decode(secretKey);
        key = Keys.hmacShaKeyFor(bytes);
    }

    public String createToken(String userId, String userRole) {
        Date date = new Date();
        long now = System.currentTimeMillis();
        return Jwts.builder()
                        .setSubject(userId)
                        .claim("userRole", userRole)
                        .setIssuedAt(new Date(now))
                        .setIssuedAt(new Date(now)) // 발급일
                        .setExpiration(new Date(now + TOKEN_TIME))
                        .signWith(key, signatureAlgorithm) // 암호화 알고리즘
                        .compact();
    }

    public Claims extractClaims(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (SignatureException  e) {
            throw  new  IllegalArgumentException ( "인증 토큰이 만료되었습니다." , e);
        } catch (ExpiredJwtException  e) {
            throw  new  IllegalArgumentException ( "인증 토큰이 만료되었습니다." , e);
        }
    }

    public boolean validate(String token) {
        try {
            extractClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }


    public String getUsername(String token) {
        return extractClaims(token).getSubject();
    }

}
