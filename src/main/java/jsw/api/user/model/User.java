package jsw.api.user.model;

import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name="users")
@Setter
@Getter
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userSeq;

    @Column(name = "usr_id")
    private String usrId;

    @Column(name = "usr_nm")
    private String usrNm;

    @Column(name = "auth_code")
    private int authCode;

    @Column(name = "phone_number")
    private String phoneNumber;

    @Column(name = "reg_dt")
    private LocalDate regdt;

    @Column(name = "use_yn")
    private String useYn;

    @Column(name = "password")
    private String password;
}
