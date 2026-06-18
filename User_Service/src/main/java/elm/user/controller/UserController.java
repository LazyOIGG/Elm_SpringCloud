package elm.user.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import elm.common.dto.ApiResponse;
import elm.common.dto.UserDTO;
import elm.common.util.TokenStore;
import elm.user.service.IUserService;
import elm.common.entity.User;

@RestController
@RequestMapping("/UserController")
@RequiredArgsConstructor
@Tag(name = "用户管理", description = "用户注册、登录、认证")
public class UserController {

    private final IUserService userService;

    @PostMapping("/getUserByIdByPass")
    @Operation(summary = "用户登录", description = "根据用户ID和密码登录")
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

    @PostMapping("/getUserById")
    @Operation(summary = "检查用户是否存在", description = "根据用户ID检查用户是否存在")
    public ApiResponse<Boolean> getUserById(@RequestBody User user) {
        boolean exists = userService.getUserById(user.getUserId());
        return ApiResponse.success(exists);
    }

    @PostMapping("/saveUser")
    @Operation(summary = "用户注册", description = "注册新用户")
    public ApiResponse<String> saveUser(@RequestBody User user) {
        try {
            userService.saveUser(user);
            return ApiResponse.success("注册成功", null);
        } catch (Exception e) {
            return ApiResponse.error("注册失败：" + e.getMessage());
        }
    }
}
