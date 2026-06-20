package elm.common.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "user")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "userId")
    private String userId;

    @Column(nullable = false)
    private String password;

    @Column(length = 50)
    private String userName;

    private Integer userSex;

    @Column(length = 200)
    private String userImg;

    @Builder.Default
    @Column(nullable = false)
    private Integer delTag = 1;
}
