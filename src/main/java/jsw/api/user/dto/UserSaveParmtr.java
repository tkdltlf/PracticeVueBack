package jsw.api.user.dto;


import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class UserSaveParmtr {
    String userId;
    String password;
    String userNm;
    String phoneNum;
    String crudMode;
    int auth;
}
