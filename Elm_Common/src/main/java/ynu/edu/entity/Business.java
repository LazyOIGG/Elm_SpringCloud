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
@Table(name = "business")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Business {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "businessId")
    private Integer businessId;

    @Column(length = 40)
    private String businessName;

    @Column(length = 50)
    private String businessAddress;

    @Column(length = 40)
    private String businessExplain;

    @Column(columnDefinition = "mediumtext")
    private String businessImg;

    private Integer orderTypeId;

    private BigDecimal starPrice;

    private BigDecimal deliveryPrice;

    @Column(length = 40)
    private String remarks;

    @OneToMany(mappedBy = "business", fetch = FetchType.LAZY)
    @JsonIgnore
    @Builder.Default
    private List<Food> foodList = new ArrayList<>();
}
