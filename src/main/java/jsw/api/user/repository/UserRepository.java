package jsw.api.user.repository;

import jsw.api.user.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface UserRepository extends JpaRepository<User,Long> {

    Page<User> findByUseYnOrderByUserSeqDesc(String useYn , Pageable pageable);
    Page<User> findByUsrIdContainingIgnoreCaseAndUseYnOrderByUserSeqDesc(String usrId,String useYn, Pageable pageable);

    Page<User> findByUsrNmContainingIgnoreCaseAndUseYnOrderByUserSeqDesc(String usrNm,String useYn, Pageable pageable);

    @Query("select u from  User u where u.useYn = 'Y' and (u.usrId like concat('%', :s, '%') or u.usrNm like concat('%', :s, '%')) order by u.userSeq desc")
    Page<User> findByUsrIdUsrNm(
            @Param("s") String s, Pageable pageable
    );

    User findByUsrId(String usrId);
}
