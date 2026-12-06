package io.chn.herb.member.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
* 积分流水
* */
@Data
@TableName("member_point_record")
public class PointRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long accountId;
    private Integer changePoints;
    private Integer balance;

    /** SIGN / ORDER_PAID / REFUND */
    private String type;

    /** 业务幂等键：签到用日期，支付用订单号 */
    private String bizNo;

    private String remark;
    private LocalDateTime createTime;
}
