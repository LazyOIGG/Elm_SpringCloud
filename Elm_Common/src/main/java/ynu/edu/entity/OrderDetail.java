package ynu.edu.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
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

    // 食品信息（非数据库字段，用于前端显示）
    @Transient
    @JsonIgnore
    private Food food;
}
