package jsw.api.login.service;

import jsw.api.login.dto.UserLoginParamtr;
import org.springframework.http.ResponseEntity;

import java.util.Map;

public interface LoginService {

    boolean userIdValidation(String userId);
    Map<String,Object> login(UserLoginParamtr paramtr);
    boolean passwordInit(String userId);
}
