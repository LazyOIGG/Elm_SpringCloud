package ynu.edu.business.controller;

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
import ynu.edu.business.service.IFoodService;
import ynu.edu.entity.Food;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * FoodController 单元测试
 * 验证食品控制器能否正常调用服务层并正确返回数据
 */
@ExtendWith(MockitoExtension.class)
class FoodControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private IFoodService foodService;

    @InjectMocks
    private FoodController foodController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(foodController).build();
    }

    private Food sampleFood() {
        return Food.builder()
                .foodId(1)
                .foodName("香辣鸡腿堡")
                .foodExplain("经典美味")
                .foodImg("burger.jpg")
                .foodPrice(new BigDecimal("18.00"))
                .businessId(1)
                .build();
    }

    private Food sampleFood2() {
        return Food.builder()
                .foodId(2)
                .foodName("薯条")
                .foodExplain("香脆可口")
                .foodImg("fries.jpg")
                .foodPrice(new BigDecimal("10.00"))
                .businessId(1)
                .build();
    }

    // ========== /listFoodByBusinessId 按商家查食品 ==========

    @Test
    @DisplayName("按商家查食品 - 有结果")
    void listFoodByBusinessId_hasResults() throws Exception {
        when(foodService.listFoodByBusinessId(1))
                .thenReturn(Arrays.asList(sampleFood(), sampleFood2()));

        mockMvc.perform(post("/FoodController/listFoodByBusinessId")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].foodName").value("香辣鸡腿堡"))
                .andExpect(jsonPath("$.data[0].foodPrice").value(18.00))
                .andExpect(jsonPath("$.data[0].businessId").value(1))
                .andExpect(jsonPath("$.data[1].foodName").value("薯条"))
                .andExpect(jsonPath("$.data[1].foodPrice").value(10.00));
    }

    @Test
    @DisplayName("按商家查食品 - 无结果")
    void listFoodByBusinessId_empty() throws Exception {
        when(foodService.listFoodByBusinessId(999))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(post("/FoodController/listFoodByBusinessId")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.length()").value(0));
    }

    // ========== /getFoodById 按ID查食品 ==========

    @Test
    @DisplayName("按ID查食品 - 找到")
    void getFoodById_found() throws Exception {
        when(foodService.getFoodById(1)).thenReturn(sampleFood());

        mockMvc.perform(post("/FoodController/getFoodById")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.foodId").value(1))
                .andExpect(jsonPath("$.data.foodName").value("香辣鸡腿堡"))
                .andExpect(jsonPath("$.data.foodPrice").value(18.00))
                .andExpect(jsonPath("$.data.businessId").value(1));
    }

    @Test
    @DisplayName("按ID查食品 - 未找到返回null")
    void getFoodById_notFound() throws Exception {
        when(foodService.getFoodById(999)).thenReturn(null);

        mockMvc.perform(post("/FoodController/getFoodById")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").doesNotExist());
    }
}
