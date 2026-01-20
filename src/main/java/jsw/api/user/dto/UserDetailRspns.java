package jsw.api.user.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserDetailRspns {
    String userId;
    String password;
    String userNm;
    String phoneNum;
    String crudMode;
    int auth;
}
