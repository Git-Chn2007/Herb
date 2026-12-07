package io.chn.herb.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
* 密码登录DTO
* */
@Data
public class PasswordLoginDTO {

    @NotBlank(message = "用户不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    // TODO 正则表达参数校验
    @Size(min = 8, max = 16, message = "密码长度需在 6-32 位之间")
    @Pattern(
            regexp = "^[a-zA-Z0-9!@#$%^&*_\\-]+$",
            message = "密码仅支持字母、数字及常用特殊字符 !@#$%^&*_- "
    )
    private String password;
}
