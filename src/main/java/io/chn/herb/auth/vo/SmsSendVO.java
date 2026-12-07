package io.chn.herb.auth.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SmsSendVO {
    private long expiresIn;
    private String code;
}
