package ynu.edu.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "food")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Food {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "foodId")
    private Integer foodId;

    @Column(length = 100)
    private String foodName;

    @Column(length = 500)
    private String foodExplain;

    @Column(length = 200)
    private String foodImg;

    private BigDecimal foodPrice;

    @Column(length = 200)
    private String remarks;

    @Column(nullable = false)
    private Integer businessId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "businessId", insertable = false, updatable = false)
    @JsonIgnore
    private Business business;
}
