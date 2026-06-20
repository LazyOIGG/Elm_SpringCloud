package elm.business.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import elm.business.service.IFoodService;
import elm.common.entity.Food;
import elm.business.repository.FoodRepository;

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
}
