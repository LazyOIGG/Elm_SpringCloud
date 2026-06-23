package ynu.edu.user.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ynu.edu.dto.ApiResponse;
import ynu.edu.entity.DeliveryAddress;
import ynu.edu.user.service.IDeliveryAddressService;

import java.util.List;

@RestController
@RequestMapping("/DeliveryAddressController")
@RequiredArgsConstructor
@Tag(name = "收货地址管理", description = "收货地址增删改查")
public class DeliveryAddressController {

    private final IDeliveryAddressService deliveryAddressService;

    @PostMapping("/saveDeliveryAddress")
    @Operation(summary = "新增收货地址")
    public ApiResponse<Integer> saveDeliveryAddress(@RequestBody DeliveryAddress deliveryAddress) {
        try {
            Integer daId = deliveryAddressService.saveDeliveryAddress(deliveryAddress);
            return ApiResponse.success("新增成功", daId);
        } catch (Exception e) {
            return ApiResponse.error("新增失败：" + e.getMessage());
        }
    }

    @PostMapping("/getDeliveryAddressById")
    @Operation(summary = "查询地址详情")
    public ApiResponse<DeliveryAddress> getDeliveryAddressById(@RequestBody Integer daId) {
        return ApiResponse.success(deliveryAddressService.getDeliveryAddressById(daId));
    }

    @PostMapping("/listDeliveryAddressByUserId")
    @Operation(summary = "查询用户地址列表")
    public ApiResponse<List<DeliveryAddress>> listDeliveryAddressByUserId(@RequestBody String userId) {
        return ApiResponse.success(deliveryAddressService.listDeliveryAddressByUserId(userId));
    }

    @PutMapping("/updateDeliveryAddress")
    @Operation(summary = "更新收货地址")
    public ApiResponse<Boolean> updateDeliveryAddress(@RequestBody DeliveryAddress deliveryAddress) {
        try {
            boolean result = deliveryAddressService.updateDeliveryAddress(deliveryAddress);
            return ApiResponse.success("更新成功", result);
        } catch (Exception e) {
            return ApiResponse.error("更新失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/removeDeliveryAddress")
    @Operation(summary = "删除收货地址")
    public ApiResponse<Boolean> removeDeliveryAddress(@RequestBody DeliveryAddress deliveryAddress) {
        try {
            boolean result = deliveryAddressService.removeDeliveryAddress(deliveryAddress.getDaId());
            return ApiResponse.success("删除成功", result);
        } catch (Exception e) {
            return ApiResponse.error("删除失败：" + e.getMessage());
        }
    }
}
