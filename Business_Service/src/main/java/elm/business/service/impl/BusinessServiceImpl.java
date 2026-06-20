package elm.business.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import elm.business.service.IBusinessService;
import elm.common.entity.Business;
import elm.business.repository.BusinessRepository;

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
