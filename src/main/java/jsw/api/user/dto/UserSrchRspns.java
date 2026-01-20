package jsw.api.user.dto;


import jsw.api.user.model.User;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class UserSrchRspns {
    List<User> user;
    long count;
}
