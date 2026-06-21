package ynu.edu.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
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

    @Column(nullable = false, length = 20)
    private String userId;

    @Column(nullable = false)
    private Integer businessId;

    @Column(length = 20)
    private String orderDate;

    private BigDecimal orderTotal;

    @Column(nullable = false)
    private Integer daId;

    @Builder.Default
    @Column(nullable = false)
    private Integer orderState = 0;

    // 订单明细（非数据库字段，用于前端显示和数据传输）
    @Transient
    @Builder.Default
    private List<OrderDetail> list = new ArrayList<>();

    // 商家信息（非数据库字段，用于前端显示）
    @Transient
    @JsonIgnore
    private Business business;
}
