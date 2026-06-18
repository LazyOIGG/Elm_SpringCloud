package elm.business.service;

import elm.common.entity.Business;
import elm.common.entity.Food;

import java.util.List;

public interface IBusinessService {
    List<Business> listBusinessByOrderTypeId(Integer orderTypeId);
    Business getBusinessById(Integer businessId);
    List<Business> listAllBusiness();
    List<Food> listFoodByBusinessId(Integer businessId);
}
