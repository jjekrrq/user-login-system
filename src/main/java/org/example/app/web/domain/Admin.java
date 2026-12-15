package org.example.app.web.domain;

import jakarta.persistence.*;
import lombok.*;
import org.example.app.web.dto.command.AdminCreateCommand;

@Entity
@Table(name = "admin")
@Getter
@Builder(access = AccessLevel.PRIVATE)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Admin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "admin_id", nullable = false, unique = true, length = 20)
    private String adminId;

    @Column(name = "admin_pw", nullable = false, length = 100)   // "salt:hash" 97자
    private String adminPw;

    @Column(name = "admin_name", nullable = false, length = 60)
    private String adminName;

    @Enumerated(EnumType.STRING)
    @Column(name = "use_yn", nullable = false, length = 1)
    private UseYn useYn;

    public static Admin createAdmin(AdminCreateCommand command) {
        return Admin.builder()
                .adminId(command.getAdminId())
                .adminPw(command.getEncodedPassword())
                .adminName(command.getAdminName())
                .useYn(command.getUseYn())
                .build();
    }

    public boolean isActive() {
        return useYn == UseYn.Y;
    }
}
