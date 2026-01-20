package jsw.api.user.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserSrchParmtr {
    String condition;
    String search;
    int pageNo;
}
