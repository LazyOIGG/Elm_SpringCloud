package elm.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderDetailDTO {
    private Integer odId;
    private Integer orderId;
    private Integer foodId;
    private Integer quantity;
    private FoodDTO food;
}
