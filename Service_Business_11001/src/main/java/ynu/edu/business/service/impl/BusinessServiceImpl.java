package ynu.edu.business.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ynu.edu.business.service.IBusinessService;
import ynu.edu.entity.Business;
import ynu.edu.business.repository.BusinessRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class BusinessServiceImpl implements IBusinessService {

    private final BusinessRepository businessRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Business> listBusinessByOrderTypeId(Integer orderTypeId) {
        return businessRepository.findByOrderTypeId(orderTypeId);
    }

    @Override
    @Transactional(readOnly = true)
    public Business getBusinessById(Integer businessId) {
        return businessRepository.findById(businessId).orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Business> listAllBusiness() {
        return businessRepository.findAllByOrderByBusinessId();
    }
}
