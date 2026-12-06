package io.chn.herb.member.vo;

import lombok.Data;

@Data
public class MemberVO {

    private Long accountId;
    private Integer points;
    private Integer growth;
    private Integer level;
    private Integer signContinuous;
    private boolean signedToday;

}
