package elm.common.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Orders {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "orderId")
    private Integer orderId;

    @Column(nullable = false)
    private String userId;

    @Column(nullable = false)
    private Integer businessId;

    @Column(length = 50)
    private String orderDate;

    private BigDecimal orderTotal;

    private Integer daId;

    @Builder.Default
    @Column(nullable = false)
    private Integer orderState = 0;

    @OneToMany(mappedBy = "orderId", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @Builder.Default
    private List<OrderDetail> list = new ArrayList<>();
}
