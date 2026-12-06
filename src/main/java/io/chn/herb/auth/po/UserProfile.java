package io.chn.herb.auth.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("user_profile")
public class UserProfile {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long accountId;

    private String nickname;

    private String avatar;

    /** 中医体质：平和质 / 气虚质 / 阳虚质… */
    private String constitution;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

}
