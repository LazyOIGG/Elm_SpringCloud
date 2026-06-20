package elm.common.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "deliveryaddress")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryAddress {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "daId")
    private Integer daId;

    @Column(length = 20, nullable = false)
    private String contactName;

    @Column(nullable = false)
    private Integer contactSex;

    @Column(length = 20, nullable = false)
    private String contactTel;

    @Column(length = 100, nullable = false)
    private String address;

    @Column(length = 20, nullable = false)
    private String userId;
}
