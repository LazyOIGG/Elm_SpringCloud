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
import ynu.edu.business.service.IBusinessService;
import ynu.edu.entity.Business;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * BusinessController 单元测试
 * 验证商家控制器能否正常调用服务层并正确返回数据
 */
@ExtendWith(MockitoExtension.class)
class BusinessControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private IBusinessService businessService;

    @InjectMocks
    private BusinessController businessController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(businessController).build();
    }

    private Business sampleBusiness() {
        return Business.builder()
                .businessId(1)
                .businessName("肯德基")
                .businessAddress("北京市朝阳区")
                .businessExplain("美味快餐")
                .businessImg("kfc.jpg")
                .orderTypeId(1)
                .starPrice(new BigDecimal("20.00"))
                .deliveryPrice(new BigDecimal("5.00"))
                .build();
    }

    private Business sampleBusiness2() {
        return Business.builder()
                .businessId(2)
                .businessName("麦当劳")
                .businessAddress("北京市海淀区")
                .businessExplain("汉堡薯条")
                .businessImg("mcd.jpg")
                .orderTypeId(1)
                .starPrice(new BigDecimal("15.00"))
                .deliveryPrice(new BigDecimal("3.00"))
                .build();
    }

    // ========== /listBusinessByOrderTypeId 按分类查商家 ==========

    @Test
    @DisplayName("按分类查商家 - 有结果")
    void listBusinessByOrderTypeId_hasResults() throws Exception {
        List<Business> businesses = Arrays.asList(sampleBusiness(), sampleBusiness2());
        when(businessService.listBusinessByOrderTypeId(1)).thenReturn(businesses);

        mockMvc.perform(post("/BusinessController/listBusinessByOrderTypeId")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].businessName").value("肯德基"))
                .andExpect(jsonPath("$.data[0].starPrice").value(20.00))
                .andExpect(jsonPath("$.data[1].businessName").value("麦当劳"));
    }

    @Test
    @DisplayName("按分类查商家 - 无结果")
    void listBusinessByOrderTypeId_empty() throws Exception {
        when(businessService.listBusinessByOrderTypeId(99)).thenReturn(Collections.emptyList());

        mockMvc.perform(post("/BusinessController/listBusinessByOrderTypeId")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("99"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.length()").value(0));
    }

    // ========== /getBusinessById 按ID查商家 ==========

    @Test
    @DisplayName("按ID查商家 - 找到")
    void getBusinessById_found() throws Exception {
        when(businessService.getBusinessById(1)).thenReturn(sampleBusiness());

        mockMvc.perform(post("/BusinessController/getBusinessById")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.businessId").value(1))
                .andExpect(jsonPath("$.data.businessName").value("肯德基"))
                .andExpect(jsonPath("$.data.businessAddress").value("北京市朝阳区"))
                .andExpect(jsonPath("$.data.starPrice").value(20.00));
    }

    @Test
    @DisplayName("按ID查商家 - 未找到返回null")
    void getBusinessById_notFound() throws Exception {
        when(businessService.getBusinessById(999)).thenReturn(null);

        mockMvc.perform(post("/BusinessController/getBusinessById")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").doesNotExist());
    }

    // ========== /listAllBusiness 查所有商家 ==========

    @Test
    @DisplayName("查所有商家 - 有结果")
    void listAllBusiness_hasResults() throws Exception {
        List<Business> businesses = Arrays.asList(sampleBusiness(), sampleBusiness2());
        when(businessService.listAllBusiness()).thenReturn(businesses);

        mockMvc.perform(post("/BusinessController/listAllBusiness")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].businessName").value("肯德基"))
                .andExpect(jsonPath("$.data[1].businessName").value("麦当劳"));
    }

    @Test
    @DisplayName("查所有商家 - 无结果")
    void listAllBusiness_empty() throws Exception {
        when(businessService.listAllBusiness()).thenReturn(Collections.emptyList());

        mockMvc.perform(post("/BusinessController/listAllBusiness")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.length()").value(0));
    }
}
