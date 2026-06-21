package ynu.edu.user.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import ynu.edu.entity.DeliveryAddress;
import ynu.edu.user.service.IDeliveryAddressService;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * DeliveryAddressController 单元测试
 * 验证收货地址控制器能否正常调用服务层并正确返回数据
 */
@ExtendWith(MockitoExtension.class)
class DeliveryAddressControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private IDeliveryAddressService deliveryAddressService;

    @InjectMocks
    private DeliveryAddressController deliveryAddressController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(deliveryAddressController).build();
    }

    private DeliveryAddress sampleAddress() {
        return DeliveryAddress.builder()
                .daId(1)
                .contactName("张三")
                .contactSex(1)
                .contactTel("13800138000")
                .address("北京市朝阳区xxx路")
                .userId("u001")
                .build();
    }

    // ========== /saveDeliveryAddress 新增地址 ==========

    @Test
    @DisplayName("新增收货地址成功")
    void saveDeliveryAddress_success() throws Exception {
        doNothing().when(deliveryAddressService).saveDeliveryAddress(any(DeliveryAddress.class));

        mockMvc.perform(post("/DeliveryAddressController/saveDeliveryAddress")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleAddress())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.msg").value("新增成功"));
    }

    @Test
    @DisplayName("新增收货地址失败 - 服务异常")
    void saveDeliveryAddress_fail() throws Exception {
        doThrow(new RuntimeException("数据库错误"))
                .when(deliveryAddressService).saveDeliveryAddress(any(DeliveryAddress.class));

        mockMvc.perform(post("/DeliveryAddressController/saveDeliveryAddress")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleAddress())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(-1))
                .andExpect(jsonPath("$.msg").value(org.hamcrest.Matchers.containsString("新增失败")));
    }

    // ========== /getDeliveryAddressById 查询地址详情 ==========

    @Test
    @DisplayName("查询地址详情成功")
    void getDeliveryAddressById_success() throws Exception {
        when(deliveryAddressService.getDeliveryAddressById(1)).thenReturn(sampleAddress());

        mockMvc.perform(post("/DeliveryAddressController/getDeliveryAddressById")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.daId").value(1))
                .andExpect(jsonPath("$.data.contactName").value("张三"))
                .andExpect(jsonPath("$.data.contactTel").value("13800138000"))
                .andExpect(jsonPath("$.data.address").value("北京市朝阳区xxx路"))
                .andExpect(jsonPath("$.data.userId").value("u001"));
    }

    // ========== /listDeliveryAddressByUserId 查询用户地址列表 ==========

    @Test
    @DisplayName("查询用户地址列表成功")
    void listDeliveryAddressByUserId_success() throws Exception {
        DeliveryAddress addr2 = DeliveryAddress.builder()
                .daId(2)
                .contactName("李四")
                .contactSex(2)
                .contactTel("13900139000")
                .address("上海市浦东新区yyy路")
                .userId("u001")
                .build();

        List<DeliveryAddress> addresses = Arrays.asList(sampleAddress(), addr2);
        when(deliveryAddressService.listDeliveryAddressByUserId(anyString())).thenReturn(addresses);

        mockMvc.perform(post("/DeliveryAddressController/listDeliveryAddressByUserId")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("\"u001\""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].contactName").value("张三"))
                .andExpect(jsonPath("$.data[1].contactName").value("李四"));
    }

    // ========== /updateDeliveryAddress 更新地址 ==========

    @Test
    @DisplayName("更新收货地址成功")
    void updateDeliveryAddress_success() throws Exception {
        doNothing().when(deliveryAddressService).updateDeliveryAddress(any(DeliveryAddress.class));

        DeliveryAddress updated = sampleAddress();
        updated.setAddress("北京市海淀区zzz路");

        mockMvc.perform(put("/DeliveryAddressController/updateDeliveryAddress")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.msg").value("更新成功"));
    }

    @Test
    @DisplayName("更新收货地址失败 - 服务异常")
    void updateDeliveryAddress_fail() throws Exception {
        doThrow(new RuntimeException("更新失败"))
                .when(deliveryAddressService).updateDeliveryAddress(any(DeliveryAddress.class));

        mockMvc.perform(put("/DeliveryAddressController/updateDeliveryAddress")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleAddress())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(-1))
                .andExpect(jsonPath("$.msg").value(org.hamcrest.Matchers.containsString("更新失败")));
    }

    // ========== /removeDeliveryAddress 删除地址 ==========

    @Test
    @DisplayName("删除收货地址成功")
    void removeDeliveryAddress_success() throws Exception {
        doNothing().when(deliveryAddressService).removeDeliveryAddress(1);

        mockMvc.perform(delete("/DeliveryAddressController/removeDeliveryAddress")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleAddress())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.msg").value("删除成功"));
    }

    @Test
    @DisplayName("删除收货地址失败 - 服务异常")
    void removeDeliveryAddress_fail() throws Exception {
        doThrow(new RuntimeException("删除失败"))
                .when(deliveryAddressService).removeDeliveryAddress(anyInt());

        mockMvc.perform(delete("/DeliveryAddressController/removeDeliveryAddress")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleAddress())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(-1))
                .andExpect(jsonPath("$.msg").value(org.hamcrest.Matchers.containsString("删除失败")));
    }
}
