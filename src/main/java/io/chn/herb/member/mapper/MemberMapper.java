package io.chn.herb.member.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.chn.herb.member.po.Member;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface MemberMapper extends BaseMapper<Member> {

    // 普遍积分业务方法
    @Update("""
        UPDATE member SET
        points = points + #{delta}, update_time = NOW() where
        account_id = #{accountId}
        """)
    int addPoints(@Param("accountId") long accountId, @Param("delta") int delta);

    // 签到专用方法
    @Update("""
        UPDATE member
        set sign_continuous = #{continuous},
        last_sign_date = #{signDate},
        points = points + #{points},
        growth = growth + #{growth},
        update_time = now()
        where account_id = #{accountId}
        """)
    int updateSign(@Param("accountId") long accountId,
                   @Param("continuous") int continuous,
                   @Param("signDate") String signDate,
                   @Param("points") int points,
                   @Param("growth") int growth);

    // 积分查询专用方法
    @Select("SELECT points FROM member WHERE account_id = #{accountId} FOR UPDATE")
    Integer selectPointsForUpdate(@Param("accountId") long accountId);

    // 会员查询专用方法
    @Select("select * from member where account_id = #{accountId} for update")
    Member selectMemberForUpdate(@Param("accountId") long accountId);
}
