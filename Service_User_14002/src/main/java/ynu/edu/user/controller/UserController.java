package ynu.edu.user.controller;

import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import ynu.edu.config.ConfigMessageProvider;
import ynu.edu.dto.ApiResponse;
import ynu.edu.dto.UserDTO;
import ynu.edu.util.TokenStore;
import ynu.edu.user.service.IUserService;
import ynu.edu.entity.User;

@Slf4j
@RestController
@RequestMapping("/UserController")
@RequiredArgsConstructor
@Tag(name = "用户管理", description = "用户注册、登录、认证")
public class UserController {

    private final IUserService userService;
    private final ConfigMessageProvider configMessageProvider;

    @GetMapping("/configMessage")
    @Operation(summary = "查看动态配置消息")
    public ApiResponse<String> configMessage() {
        return ApiResponse.success(configMessageProvider.getMessage());
    }

    @PostMapping("/getUserByIdByPass")
    @Operation(summary = "用户登录", description = "根据用户ID和密码登录")
    @Bulkhead(name = "bulkheadA", fallbackMethod = "getUserByIdByPassDown")
    public ApiResponse<UserDTO> getUserByIdByPass(@RequestBody User user) {
        User foundUser = userService.getUserByIdByPass(user.getUserId(), user.getPassword());
        if (foundUser != null) {
            String token = TokenStore.createToken(foundUser.getUserId());
            UserDTO dto = UserDTO.builder()
                    .userId(foundUser.getUserId())
                    .userName(foundUser.getUserName())
                    .userSex(foundUser.getUserSex())
                    .userImg(foundUser.getUserImg())
                    .build();
            return ApiResponse.success("登录成功，token=" + token, dto);
        }
        return ApiResponse.error("用户不存在或密码错误");
    }

    public ApiResponse<UserDTO> getUserByIdByPassDown(User user, Throwable t) {
        log.warn("[隔板降级] 类型: @Bulkhead | 接口: /UserController/getUserByIdByPass | 原因: {}",
                t.getMessage());
        return ApiResponse.error("服务繁忙，请稍后重试");
    }

    @PostMapping("/getUserById")
    @Operation(summary = "检查用户是否存在", description = "根据用户ID检查用户是否存在")
    public ApiResponse<Boolean> getUserById(@RequestBody User user) {
        boolean exists = userService.getUserById(user.getUserId());
        return ApiResponse.success(exists);
    }

    @PostMapping("/saveUser")
    @Operation(summary = "用户注册", description = "注册新用户")
    @RateLimiter(name = "rateLimiterA", fallbackMethod = "saveUserDown")
    public ApiResponse<String> saveUser(@RequestBody User user) {
        try {
            userService.saveUser(user);
            return ApiResponse.success("注册成功", null);
        } catch (Exception e) {
            return ApiResponse.error("注册失败：" + e.getMessage());
        }
    }

    public ApiResponse<String> saveUserDown(User user, Throwable t) {
        log.warn("[限流降级] 类型: @RateLimiter | 接口: /UserController/saveUser | 原因: {}",
                t.getMessage());
        return ApiResponse.error("请求过于频繁，请稍后重试");
    }
}
