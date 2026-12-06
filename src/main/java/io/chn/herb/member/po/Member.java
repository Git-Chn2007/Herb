package io.chn.herb.member.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import lombok.Data;

import java.time.LocalDateTime;
import java.time.LocalDate;

@Data
@TableName("member")
public class Member {
    @TableId(value = "account_id", type = IdType.INPUT)
    private Long accountId;

    private Integer points;
    private Integer growth;
    private Integer level;
    private Integer signContinuous;
    private LocalDate lastSignDate;

    @Version
    private Integer version;
    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
