package io.chn.herb.mq.reliable;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface MqFailLogMapper extends BaseMapper<MqFailLogPo> {
    // 处理NACK && RETURN双重到达导致数据库插入重复报错
    @Insert("""
            INSERT INTO mq_fail_log
                (message_id, biz_type, exchange_name, routing_key, message_body, fail_reason,
                 status, retry_count, next_retry_time)
            VALUES
                (#{messageId}, #{bizType}, #{exchangeName}, #{routingKey}, #{messageBody}, #{failReason},
                 0, 0, #{nextRetryTime})
            ON DUPLICATE KEY UPDATE
                fail_reason = VALUES(fail_reason),
                update_time = NOW()
            """)
    int upsert(MqFailLogPo po);

    // 查询消息失败表的消息数据
    @Select(""" 
            select * from mq_fail_log
            where status = 0 and next_retry_time <= now()
            order by id
            LIMIT #{limit}
            """)
    List<MqFailLogPo> selectPending(@Param("limit") String limit);


}
