package io.chn.herb.member.service;

import io.chn.herb.common.PageResult;
import io.chn.herb.member.po.PointRecord;
import io.chn.herb.member.vo.MemberVO;
import io.chn.herb.member.vo.SignResultVO;

import java.util.List;

public interface MemberService {

    /**
    * 加积分 需在调用方法的事务中执行 才能和业务数据一起提交/回滚
    * */

    int addPoints(long accountId, int points, String type, String bizNo, String remark);


    MemberVO info();

    SignResultVO sign();

    PageResult<PointRecord> records(long page, long size);
}
