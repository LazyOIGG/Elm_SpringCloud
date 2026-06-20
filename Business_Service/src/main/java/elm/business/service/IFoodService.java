package elm.business.service;

import elm.common.entity.Food;

import java.util.List;

public interface IFoodService {
    List<Food> listFoodByBusinessId(Integer businessId);
}
