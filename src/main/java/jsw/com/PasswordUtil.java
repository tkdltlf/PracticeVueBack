package jsw.com;

import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Component;


public final class PasswordUtil {
    private static final int cost = 10;

    // 회원가입: 평문 -> 해시
    public static String hash(String rawPassword) {
        if (rawPassword == null || rawPassword.isBlank()) {
            throw new IllegalArgumentException("비밀번호가 비어있습니다.");
        }
        return BCrypt.hashpw(rawPassword, BCrypt.gensalt(cost));
    }

    // 로그인: 평문 vs DB 해시 비교
    public static boolean matches(String rawPassword, String hashedPassword) {
        if (rawPassword == null || hashedPassword == null) return false;
        return BCrypt.checkpw(rawPassword, hashedPassword);
    }
}
