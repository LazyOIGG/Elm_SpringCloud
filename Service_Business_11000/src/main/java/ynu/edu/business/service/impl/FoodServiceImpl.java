package ynu.edu.business.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ynu.edu.business.service.IFoodService;
import ynu.edu.entity.Food;
import ynu.edu.business.repository.FoodRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class FoodServiceImpl implements IFoodService {

    private final FoodRepository foodRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Food> listFoodByBusinessId(Integer businessId) {
        return foodRepository.findByBusinessId(businessId);
    }

    @Override
    @Transactional(readOnly = true)
    public Food getFoodById(Integer foodId) {
        return foodRepository.findById(foodId).orElse(null);
    }
}
