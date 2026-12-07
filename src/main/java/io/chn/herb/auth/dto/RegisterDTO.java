package io.chn.herb.auth.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
* 注册DTO
* */

@Data
public class RegisterDTO {

    @NotBlank(message = "用户不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Size(min = 8, max = 16, message = "密码长度需在 6-32 位之间")
    @Pattern(
            regexp = "^[a-zA-Z0-9!@#$%^&*_\\-]+$",
            message = "密码仅支持字母、数字及常用特殊字符 !@#$%^&*_- "
    )
    private String password;

    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    private String nickName;
}
