package io.chn.herb.member.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.chn.herb.member.po.PointRecord;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface PointRecordMapper extends BaseMapper<PointRecord> {
    /**
    * 幂等插入积分流水
    * */
    @Insert("""
        INSERT IGNORE INTO member_point_record
        (account_id,change_points, balance, type, biz_no, remark)
        VALUES (#{accountId}, #{pointType}, #{point}, #{reason}, #{createTime}, #{remark})
        """)
    int insertIgnore(@Param("accountId") long accountId,
                     @Param("changePoints") int changePoints,
                     @Param("balance") int balance,
                     @Param("type") String type,
                     @Param("bizNo") String bizNo,
                     @Param("remark") String remark);
}
