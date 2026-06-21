package ynu.edu.entity;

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
    @Column(name = "userId", length = 20)
    private String userId;

    @Column(nullable = false, length = 20)
    private String password;

    @Column(length = 20)
    private String userName;

    private Integer userSex;

    @Column(columnDefinition = "mediumtext")
    private String userImg;

    @Builder.Default
    @Column(nullable = false)
    private Integer delTag = 1;
}
