package jsw.api.login.web;

import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jsw.api.login.dto.UserLoginParamtr;
import jsw.api.login.service.LoginService;
import jsw.api.user.dto.UserSaveParmtr;
import jsw.api.user.service.UserService;
import jsw.com.JwtUtil;
import jsw.config.CookieUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class LoginController {

    private final LoginService loginService;
    private final UserService userService;
    private final JwtUtil jwtUtil;

    @PostMapping("/validation")
    public ResponseEntity<?> postUserValidation(@ModelAttribute UserLoginParamtr paramtr){
        boolean exits =  loginService.userIdValidation(paramtr.getUserId());
        if (exits == true){
            return ResponseEntity.ok(exits);
        }else {
            exits = false;
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body("이미 사용 중인 아이디입니다.");
        }
    }

    @PostMapping("/register")
    public ResponseEntity<Object> postUserRegister(@ModelAttribute UserSaveParmtr save){
        save.setCrudMode("I");
        int result = userService.saveUser(save);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/login")
    public ResponseEntity<?> publicLogin(@ModelAttribute UserLoginParamtr paramtr){
        Map<String,Object> response = loginService.login(paramtr);
        Object tokenObj = response.get("token");
        if (tokenObj instanceof String token && !token.isBlank()) {

            // tokenExp가 "쿠키 Max-Age로 쓸 TTL(초)"라고 가정
            long expSeconds = 0L;
            Object expObj = response.get("tokenExp");
            if (expObj instanceof Number n) {
                expSeconds = n.longValue();
            } else if (expObj instanceof String s && !s.isBlank()) {
                expSeconds = Long.parseLong(s);
            } else {
                // exp가 없으면 기본값(예: 1시간) 또는 예외 처리
                expSeconds = 60 * 60;
            }

            ResponseCookie cookie = ResponseCookie.from("access_token", token)
                    //.httpOnly(true)
                    .secure(true) // 로컬 http 개발이면 false 또는 프로필 분기 권장
                    .path("/")
                    .maxAge(Duration.ofSeconds(expSeconds))
                    .sameSite("Lax")
                    .build();

            // 보안상 토큰은 바디에서 제거 권장
            response.remove("token");

            return ResponseEntity
                    .ok()
                    .header(HttpHeaders.SET_COOKIE, cookie.toString())
                    .body(response);
        }
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body("아이디 또는 비밀번호가 올바르지 않습니다.");
    }

    @PostMapping("/me")
    public ResponseEntity<?> me(HttpServletRequest request) {
        String token = CookieUtil.getCookieValue(request, "access_token");

        if (token == null || token.isBlank()) {
            Map<String, Object> body = new HashMap<>();
            body.put("authenticated", false);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(body);
        }

        try {
            // 토큰 검증 + Claims 추출 (서명/만료 포함)
            Claims claims = jwtUtil.extractClaims(token);

            String userId = claims.getSubject();              // 보통 subject에 userId
            long tokenExp = claims.getExpiration().getTime(); // 만료시각(ms)

            Map<String, Object> body = new HashMap<>();
            body.put("authenticated", true);
            body.put("userId", userId);
            body.put("tokenExp", tokenExp);

            return ResponseEntity.ok(body);

        } catch (Exception e) {
            // 만료/서명 오류/형식 오류 등 모두 비로그인 취급
            Map<String, Object> body = new HashMap<>();
            body.put("authenticated", false);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(body);
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request){
        ResponseCookie responseCookie = ResponseCookie.from("access_token", "")
                //.httpOnly(true)
                .secure(true)              // 로컬 http 개발이면 false 또는 프로필 분기
                .path("/")                 // 로그인 때 path("/")로 만들었으면 동일해야 함
                .sameSite("Lax")           // 로그인 때와 동일하게
                .maxAge(Duration.ZERO)     // 즉시 만료(삭제)
                .build();
        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, responseCookie.toString()).body("logout");
    }

    @PostMapping("/password/init")
    public ResponseEntity<?> passwordInit(@ModelAttribute UserLoginParamtr paramtr){

        boolean exits =  loginService.passwordInit(paramtr.getUserId());
        if (exits == true){
            return ResponseEntity.ok(exits);
        }else {
            exits = false;
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body("계정이 없습니다.");
        }
    }
}
