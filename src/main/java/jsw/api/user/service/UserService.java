package jsw.api.user.service;

import jsw.api.user.dto.*;
import jsw.api.user.model.User;

import java.util.List;

public interface UserService {
    UserSrchRspns listUsers(UserSrchParmtr p);
    int saveUser(UserSaveParmtr p);
    UserDetailRspns getUser(UserDetailParmtr p);
}
