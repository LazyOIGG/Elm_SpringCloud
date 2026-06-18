package elm.common.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "orderdetailet")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderDetail {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "odId")
    private Integer odId;

    @Column(nullable = false)
    private Integer orderId;

    @Column(nullable = false)
    private Integer foodId;

    @Column(nullable = false)
    private Integer quantity;
}
