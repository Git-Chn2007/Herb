package io.chn.herb.auth.vo;

import lombok.Data;

@Data
public class UserInfoVO {
    private String accountId;
    private String username;
    private String nickname;
    private String avatar;
    private String role;
    private Integer points;
    private Integer level;
}
