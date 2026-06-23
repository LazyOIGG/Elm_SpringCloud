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
import ynu.edu.entity.User;
import ynu.edu.user.service.IUserService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * UserController 单元测试
 * 验证控制器能否正常调用服务层并正确返回数据
 */
@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private IUserService userService;

    @InjectMocks
    private UserController userController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(userController).build();
    }

    // ========== /getUserByIdByPass 登录 ==========

    @Test
    @DisplayName("登录成功 - 返回用户信息和token")
    void getUserByIdByPass_success() throws Exception {
        User mockUser = User.builder()
                .userId("u001")
                .password("123456")
                .userName("张三")
                .userSex(1)
                .userImg("img.jpg")
                .build();

        when(userService.getUserByIdByPass("u001", "123456")).thenReturn(mockUser);

        User request = User.builder().userId("u001").password("123456").build();

        mockMvc.perform(post("/UserController/getUserByIdByPass")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.userId").value("u001"))
                .andExpect(jsonPath("$.data.userName").value("张三"))
                .andExpect(jsonPath("$.data.userSex").value(1))
                .andExpect(jsonPath("$.data.userImg").value("img.jpg"))
                .andExpect(jsonPath("$.msg").value(org.hamcrest.Matchers.containsString("登录成功")));
    }

    @Test
    @DisplayName("登录失败 - 用户不存在或密码错误")
    void getUserByIdByPass_fail() throws Exception {
        when(userService.getUserByIdByPass("u001", "wrong")).thenReturn(null);

        User request = User.builder().userId("u001").password("wrong").build();

        mockMvc.perform(post("/UserController/getUserByIdByPass")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(-1))
                .andExpect(jsonPath("$.msg").value("用户不存在或密码错误"))
                .andExpect(jsonPath("$.data").doesNotExist());
    }

    // ========== /getUserById 检查用户存在 ==========

    @Test
    @DisplayName("检查用户存在 - 用户存在返回true")
    void getUserById_exists() throws Exception {
        when(userService.getUserById("u001")).thenReturn(true);

        User request = User.builder().userId("u001").build();

        mockMvc.perform(post("/UserController/getUserById")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    @DisplayName("检查用户存在 - 用户不存在返回false")
    void getUserById_notExists() throws Exception {
        when(userService.getUserById("u999")).thenReturn(false);

        User request = User.builder().userId("u999").build();

        mockMvc.perform(post("/UserController/getUserById")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(false));
    }

    // ========== /saveUser 注册 ==========

    @Test
    @DisplayName("用户注册成功")
    void saveUser_success() throws Exception {
        User newUser = User.builder()
                .userId("u002")
                .password("123456")
                .userName("李四")
                .userSex(2)
                .build();

        when(userService.saveUser(any(User.class))).thenReturn(newUser);

        mockMvc.perform(post("/UserController/saveUser")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newUser)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.msg").value("注册成功"));
    }

    @Test
    @DisplayName("用户注册失败 - 服务异常")
    void saveUser_fail() throws Exception {
        when(userService.saveUser(any(User.class)))
                .thenThrow(new RuntimeException("数据库错误"));

        User newUser = User.builder()
                .userId("u002")
                .password("123456")
                .userName("李四")
                .build();

        mockMvc.perform(post("/UserController/saveUser")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newUser)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(-1))
                .andExpect(jsonPath("$.msg").value(org.hamcrest.Matchers.containsString("注册失败")));
    }
}
