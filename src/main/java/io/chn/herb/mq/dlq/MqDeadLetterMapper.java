package io.chn.herb.mq.dlq;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface MqDeadLetterMapper extends BaseMapper<MqDeadLetterPO> {

    /*
    * 更改死信消息状态
    * */

    @Update("update mq_dead_letter set replay_status = #{status} where id = #{id}")
    int updateReplayStatus(@Param("id") Long id, @Param("status") int status);
}
