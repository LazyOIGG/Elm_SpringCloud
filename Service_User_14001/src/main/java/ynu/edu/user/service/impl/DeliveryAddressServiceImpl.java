package ynu.edu.user.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ynu.edu.user.service.IDeliveryAddressService;
import ynu.edu.entity.DeliveryAddress;
import ynu.edu.user.repository.DeliveryAddressRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class DeliveryAddressServiceImpl implements IDeliveryAddressService {

    private final DeliveryAddressRepository deliveryAddressRepository;

    @Override
    public Integer saveDeliveryAddress(DeliveryAddress deliveryAddress) {
        DeliveryAddress saved = deliveryAddressRepository.save(deliveryAddress);
        return saved.getDaId();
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
    public boolean updateDeliveryAddress(DeliveryAddress deliveryAddress) {
        deliveryAddressRepository.save(deliveryAddress);
        return true;
    }

    @Override
    public boolean removeDeliveryAddress(Integer daId) {
        deliveryAddressRepository.deleteById(daId);
        return true;
    }
}
