package elm.user.service;

import elm.common.entity.DeliveryAddress;

import java.util.List;

public interface IDeliveryAddressService {
    void saveDeliveryAddress(DeliveryAddress deliveryAddress);
    DeliveryAddress getDeliveryAddressById(Integer daId);
    List<DeliveryAddress> listDeliveryAddressByUserId(String userId);
    void updateDeliveryAddress(DeliveryAddress deliveryAddress);
    void removeDeliveryAddress(Integer daId);
}
