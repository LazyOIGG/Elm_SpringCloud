package ynu.edu.user.service;

import ynu.edu.entity.DeliveryAddress;

import java.util.List;

public interface IDeliveryAddressService {
    Integer saveDeliveryAddress(DeliveryAddress deliveryAddress);
    DeliveryAddress getDeliveryAddressById(Integer daId);
    List<DeliveryAddress> listDeliveryAddressByUserId(String userId);
    boolean updateDeliveryAddress(DeliveryAddress deliveryAddress);
    boolean removeDeliveryAddress(Integer daId);
}
