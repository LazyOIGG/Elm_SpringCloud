package ynu.edu.cart.controller;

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
import ynu.edu.cart.service.ICartService;
import ynu.edu.entity.Cart;

import java.util.Arrays;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * CartController 单元测试
 * 验证购物车控制器能否正常调用服务层并正确返回数据
 */
@ExtendWith(MockitoExtension.class)
class CartControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private ICartService cartService;

    @InjectMocks
    private CartController cartController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(cartController).build();
    }

    private Cart sampleCart() {
        return Cart.builder()
                .cartId(1)
                .foodId(1)
                .businessId(1)
                .userId("u001")
                .quantity(2)
                .build();
    }

    // ========== /listCart 查询购物车 ==========

    @Test
    @DisplayName("查询购物车 - 有结果")
    void listCart_hasResults() throws Exception {
        Cart cart2 = Cart.builder()
                .cartId(2).foodId(2).businessId(1).userId("u001").quantity(1).build();

        when(cartService.listCart("u001", 1))
                .thenReturn(Arrays.asList(sampleCart(), cart2));

        Cart request = Cart.builder().userId("u001").businessId(1).build();

        mockMvc.perform(post("/CartController/listCart")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].foodId").value(1))
                .andExpect(jsonPath("$.data[0].quantity").value(2))
                .andExpect(jsonPath("$.data[0].userId").value("u001"))
                .andExpect(jsonPath("$.data[1].foodId").value(2))
                .andExpect(jsonPath("$.data[1].quantity").value(1));
    }

    @Test
    @DisplayName("查询购物车 - 空购物车")
    void listCart_empty() throws Exception {
        when(cartService.listCart("u001", 1)).thenReturn(Collections.emptyList());

        Cart request = Cart.builder().userId("u001").businessId(1).build();

        mockMvc.perform(post("/CartController/listCart")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.length()").value(0));
    }

    // ========== /saveCart 添加购物车 ==========

    @Test
    @DisplayName("添加购物车成功")
    void saveCart_success() throws Exception {
        when(cartService.saveCart(any(Cart.class))).thenReturn(1);

        mockMvc.perform(post("/CartController/saveCart")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleCart())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.msg").value("添加成功"));
    }

    @Test
    @DisplayName("添加购物车失败 - 服务异常")
    void saveCart_fail() throws Exception {
        when(cartService.saveCart(any(Cart.class)))
                .thenThrow(new RuntimeException("添加失败"));

        mockMvc.perform(post("/CartController/saveCart")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleCart())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(-1))
                .andExpect(jsonPath("$.msg").value(org.hamcrest.Matchers.containsString("添加失败")));
    }

    // ========== /updateCart 更新购物车 ==========

    @Test
    @DisplayName("更新购物车成功")
    void updateCart_success() throws Exception {
        when(cartService.updateCart(any(Cart.class))).thenReturn(1);

        Cart updated = sampleCart();
        updated.setQuantity(5);

        mockMvc.perform(put("/CartController/updateCart")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.msg").value("更新成功"));
    }

    @Test
    @DisplayName("更新购物车失败 - 服务异常")
    void updateCart_fail() throws Exception {
        when(cartService.updateCart(any(Cart.class)))
                .thenThrow(new RuntimeException("更新失败"));

        mockMvc.perform(put("/CartController/updateCart")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleCart())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(-1))
                .andExpect(jsonPath("$.msg").value(org.hamcrest.Matchers.containsString("更新失败")));
    }

    // ========== /removeCart 删除购物车项 ==========

    @Test
    @DisplayName("删除购物车项成功")
    void removeCart_success() throws Exception {
        when(cartService.removeCart(any(Cart.class))).thenReturn(1);

        mockMvc.perform(delete("/CartController/removeCart")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleCart())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.msg").value("删除成功"));
    }

    @Test
    @DisplayName("删除购物车项失败 - 服务异常")
    void removeCart_fail() throws Exception {
        when(cartService.removeCart(any(Cart.class)))
                .thenThrow(new RuntimeException("删除失败"));

        mockMvc.perform(delete("/CartController/removeCart")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleCart())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(-1))
                .andExpect(jsonPath("$.msg").value(org.hamcrest.Matchers.containsString("删除失败")));
    }

    // ========== /clearCart 清空购物车 ==========

    @Test
    @DisplayName("清空购物车成功")
    void clearCart_success() throws Exception {
        Cart request = Cart.builder().userId("u001").businessId(1).build();

        mockMvc.perform(post("/CartController/clearCart")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.msg").value("清空成功"));
    }

    @Test
    @DisplayName("清空购物车失败 - 服务异常")
    void clearCart_fail() throws Exception {
        doThrow(new RuntimeException("清空失败"))
                .when(cartService).clearCart(anyString(), anyInt());

        Cart request = Cart.builder().userId("u001").businessId(1).build();

        mockMvc.perform(post("/CartController/clearCart")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(-1))
                .andExpect(jsonPath("$.msg").value(org.hamcrest.Matchers.containsString("清空失败")));
    }
}
