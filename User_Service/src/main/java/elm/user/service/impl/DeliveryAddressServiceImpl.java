package elm.user.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import elm.user.service.IDeliveryAddressService;
import elm.common.entity.DeliveryAddress;
import elm.user.repository.DeliveryAddressRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class DeliveryAddressServiceImpl implements IDeliveryAddressService {

    private final DeliveryAddressRepository deliveryAddressRepository;

    @Override
    public void saveDeliveryAddress(DeliveryAddress deliveryAddress) {
        deliveryAddressRepository.save(deliveryAddress);
    }

    @Override
    @Transactional(readOnly = true)
    public DeliveryAddress getDeliveryAddressById(Integer daId) {
        return deliveryAddressRepository.findById(daId).orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeliveryAddress> listDeliveryAddressByUserId(String userId) {
        return deliveryAddressRepository.findByUserId(userId);
    }

    @Override
    public void updateDeliveryAddress(DeliveryAddress deliveryAddress) {
        deliveryAddressRepository.save(deliveryAddress);
    }

    @Override
    public void removeDeliveryAddress(Integer daId) {
        deliveryAddressRepository.deleteById(daId);
    }
}
