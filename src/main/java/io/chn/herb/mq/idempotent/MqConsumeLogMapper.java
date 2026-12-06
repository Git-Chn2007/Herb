package io.chn.herb.mq.idempotent;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface MqConsumeLogMapper extends BaseMapper<MqConsumeLogPO> {

    /*
    * 数据库唯一索引兜底
    * Insert Ignore : 唯一约束冲突不会报错而是返回0
    * */

    @Insert("INSERT IGNORE into mq_consume_log(message_id, consumer)  values (#{messageId}, #{consumer})" )
    int insertIgnore(@Param("messageId") String messageId, @Param("consumer") String consumer);
}
