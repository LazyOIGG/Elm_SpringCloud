package ynu.edu.business.service;

import ynu.edu.entity.Food;

import java.util.List;

public interface IFoodService {
    List<Food> listFoodByBusinessId(Integer businessId);

    Food getFoodById(Integer foodId);
}
