package ynu.edu.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "cart")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Cart {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cartId")
    private Integer cartId;

    @Column(nullable = false)
    private Integer foodId;

    @Column(nullable = false)
    private Integer businessId;

    @Column(nullable = false, length = 20)
    private String userId;

    @Builder.Default
    @Column(nullable = false)
    private Integer quantity = 1;
}
