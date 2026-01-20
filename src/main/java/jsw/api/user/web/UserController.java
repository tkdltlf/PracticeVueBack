package jsw.api.user.web;

import jsw.api.user.dto.*;
import jsw.api.user.model.User;
import jsw.api.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;

    @GetMapping("/list")
    public UserSrchRspns getUsers(@ModelAttribute UserSrchParmtr srch) {
        return userService.listUsers(srch);
    }

    @PostMapping("/save")
    public  void postSaveUser(@ModelAttribute UserSaveParmtr save){
        userService.saveUser(save);
    }

    @GetMapping("/detail")
    public UserDetailRspns getUser(@ModelAttribute UserDetailParmtr detail){
        return userService.getUser(detail);
    }
}
