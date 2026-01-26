package jsw.api.user.service.impl;

import jsw.api.user.dto.*;
import jsw.api.user.model.User;
import jsw.api.user.repository.UserRepository;
import jsw.api.user.service.UserService;
import jsw.com.PasswordUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service("UserService")
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;


    @Transactional(readOnly = true)
    public UserSrchRspns listUsers(UserSrchParmtr p) {
        String condition = (p != null && p.getCondition() != null) ? p.getCondition().trim() : "";
        String search = (p != null && p.getSearch() != null) ? p.getSearch().trim() : "";

        int pageNo = p.getPageNo();
        if (pageNo < 1) pageNo = 1;

        int size = 10;
        Pageable pageable = PageRequest.of(pageNo - 1, size, Sort.by(Sort.Direction.DESC, "userSeq"));

        Page<User> page;

        if (search.isEmpty()) {
            page = userRepository.findByUseYnOrderByUserSeqDesc("Y", pageable);
        } else if ("Id".equalsIgnoreCase(condition)) {
            page = userRepository.findByUsrIdContainingIgnoreCaseAndUseYnOrderByUserSeqDesc(search, "Y", pageable);
        } else if ("Name".equalsIgnoreCase(condition)) {
            page = userRepository.findByUsrNmContainingIgnoreCaseAndUseYnOrderByUserSeqDesc(search, "Y", pageable);
        } else {
            // 통합검색 (Id OR Name) AND useYn='Y'
            page = userRepository.findByUsrIdUsrNm(search, pageable);
        }

        UserSrchRspns rsp = new UserSrchRspns();
        rsp.setUser(page.getContent());
        rsp.setCount(page.getTotalElements());

        // (선택) 응답에 페이지 정보도 담고 싶으면 DTO에 필드 추가 후 세팅
        // rsp.setPageNo(pageNo);
        // rsp.setTotalPages(page.getTotalPages());

        return rsp;
    }

    @Transactional
    @Override
    public int saveUser(UserSaveParmtr p) {
        if ("I".equals(p.getCrudMode())){
            User user = new User();
            user.setUsrId(p.getUserId());
            user.setPassword(PasswordUtil.hash(p.getPassword()));
            user.setRegdt(LocalDate.now());
            user.setAuthCode(p.getAuth());
            user.setUsrNm(p.getUserNm());
            user.setUseYn("Y");
            user.setPhoneNumber(p.getPhoneNum());
            userRepository.save(user);
        } else if ("U".equals(p.getCrudMode())) {
            String userId = p.getUserId();
            User user =  userRepository.findByUsrId(userId);
            user.setPassword(PasswordUtil.hash(p.getPassword()));
            user.setAuthCode(p.getAuth());
            user.setUsrNm(p.getUserNm());
            user.setPhoneNumber(p.getPhoneNum());
        }

        return 1;
    }

    @Override
    public UserDetailRspns getUser(UserDetailParmtr p) {
        String userId = p.getUserId();
        User user =  userRepository.findByUsrId(userId);

        UserDetailRspns rspns = new UserDetailRspns();
        rspns.setUserId(user.getUsrId());
        rspns.setUserNm(user.getUsrNm());
        rspns.setAuth(user.getAuthCode());
        rspns.setPhoneNum(user.getPhoneNumber());
        return  rspns;
    }

}
