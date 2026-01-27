package jsw.api.login.service.impl;

import io.jsonwebtoken.Claims;
import jsw.api.login.dto.UserLoginParamtr;
import jsw.api.login.service.LoginService;
import jsw.api.user.model.User;
import jsw.api.user.repository.UserRepository;
import jsw.com.JwtUtil;
import jsw.com.PasswordUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service("LoginService")
@RequiredArgsConstructor
public class LoginServiceImpl implements LoginService {

    private final UserRepository userRepository;

    private final JwtUtil jwtUtil;

    private final Map<String, String> map = new HashMap<>() {{
        put("1", "팀장");
        put("2", "과장");
        put("3", "대리");
        put("4", "사원");
    }};
    @Override
    public boolean userIdValidation(String userId) {
        User user = userRepository.findByUsrId(userId);

        if (user == null){
            return true; //아이디 없을 경우 true반환
        }else {
            return false; //아이디 존재할 경우 false반환
        }
    }

    @Override
    public Map<String,Object> login(UserLoginParamtr paramtr) {
        User user = userRepository.findByUsrId(paramtr.getUserId());
        Map<String, Object> response = new HashMap<>();
        if (user == null){
            response.put("message","계정이 존재하지 않습니다.");
            return response;
        }
        boolean passwordMatch = PasswordUtil.matches(paramtr.getPassword(),user.getPassword());
        if (passwordMatch == false){
            response.put("message","비밀번호가 일치하지 않습니다.");
            return response;
        }
        String token = jwtUtil.createToken(user.getUsrId(), map.get(user.getAuthCode()));
        response.put("token", token);
        Claims claims = jwtUtil.extractClaims(token);
        response.put("tokenExp",claims.getExpiration());

        return response;
    }

    @Override
    public boolean passwordInit(String userId) {
        User user = userRepository.findByUsrId(userId);
        String password = "1234";

        if (user == null){
            return false; //아이디 없을 경우 true반환
        }

        String hash = PasswordUtil.hash(password);
        user.setPassword(hash);
        userRepository.save(user);
        return true;
    }
}
