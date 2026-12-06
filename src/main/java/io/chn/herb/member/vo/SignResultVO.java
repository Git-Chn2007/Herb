package io.chn.herb.member.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SignResultVO {

    private int points;
    private int continuous;
    private int totalPoints;
}
