package io.chn.herb.member.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.chn.herb.common.BusinessException;
import io.chn.herb.common.PageResult;
import io.chn.herb.common.StatusCode;
import io.chn.herb.common.constant.RedisKeys;
import io.chn.herb.common.context.UserContext;
import io.chn.herb.member.mapper.MemberMapper;
import io.chn.herb.member.mapper.PointRecordMapper;
import io.chn.herb.member.po.Member;
import io.chn.herb.member.po.PointRecord;
import io.chn.herb.member.service.MemberService;
import io.chn.herb.member.vo.MemberVO;
import io.chn.herb.member.vo.SignResultVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
* 签到使用redis+数据库
 * Redis Bitmap 负责“高并发下的原子判重”和“月度签到日历”展示，占用极小
 * MySQL 流水负责“账本”，唯一索引 (type=SIGN, biz_no=日期) 是最终幂等保证
 * 两者之间用“补偿”兜底：数据库失败就把 Redis 的位清掉，允许用户重试
* */
@Slf4j
@Service
public class MemberServiceImpl implements MemberService {

    private static final int SIGN_POINTS = 10;
    private static final int SIGN_GROWTH = 5;
    private static final long BITMAP_TTL_SECONDS = 62L * 24 * 3600;
    private static final DateTimeFormatter MONTH = DateTimeFormatter.ofPattern("yyyyMM");

    private final MemberMapper memberMapper;
    private final PointRecordMapper pointRecordMapper;
    private final StringRedisTemplate redisTemplate;
    private final RedisScript<Long> signScript;

    public MemberServiceImpl(MemberMapper memberMapper,
                             PointRecordMapper pointRecordMapper,
                             StringRedisTemplate redisTemplate,
                             @Qualifier("signScript") RedisScript<Long> signScript) {
        this.memberMapper = memberMapper;
        this.pointRecordMapper = pointRecordMapper;
        this.redisTemplate = redisTemplate;
        this.signScript = signScript;
    }

    /**
     * 添加积分
     * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int addPoints(long accountId, int points, String type, String bizNo, String remark) {
        if (points <= 0) {
            return 0;
        }
        // 读取用户积分信息
        Integer current = memberMapper.selectPointsForUpdate(accountId);
        if (current == null) {
            log.warn("会员不存在，跳过加积分 accountId={}", accountId);
            return 0;
        }

        // 幂等性校验
        int balance = current + points;
        int inserted = pointRecordMapper.insertIgnore(accountId, points, balance, type, bizNo, remark);
        if (inserted == 0) {
            log.info("积分流水已存在，幂等跳过 accountId={} type={} bizNo={}", accountId, type, bizNo);
            return 0;
        }

        memberMapper.addPoints(accountId, points);
        return points;
    }

    @Override
    public SignResultVO sign() {
        // 获取当前用户id
        long accountId = UserContext.requireAccountId();
        LocalDate today = LocalDate.now();
        // 获取Key
        String key = RedisKeys.Member.signBitmap(accountId, today.format(MONTH));
        // 计算位图的偏移量
        int offset = today.getDayOfMonth() - 1;

        // redis 原子判重 + 置位
        Long result = redisTemplate.execute(signScript, List.of(key), String.valueOf(offset), String.valueOf(BITMAP_TTL_SECONDS));
        if (result == 0L) {
            throw new BusinessException(StatusCode.SIGN_ALREADY);
        }

        /**
        * 签到落库逻辑
        * */
        try {
            Member member = memberMapper.selectMemberForUpdate(accountId);
            if (member == null) {
                throw new BusinessException(StatusCode.USER_NOT_FOUND);
            }

            // 计算连续签到天数
            int continuous = 1;
            if (member.getLastSignDate() != null && member.getLastSignDate().plusDays(1).equals(today)) {
                continuous = member.getSignContinuous() + 1;
            }

            // 流水表 幂等判断 兜底
            int balance = member.getPoints() + SIGN_POINTS;
            int inserted = pointRecordMapper.insertIgnore(accountId, SIGN_POINTS, balance, "SIGN", today.format(DateTimeFormatter.ofPattern("yyyyMMdd")), "签到");
            if (inserted == 0) {
                // 补偿redis
                redisTemplate.opsForValue().setBit(key, offset, true);
                throw new BusinessException(StatusCode.SIGN_ALREADY);
            }

            // 更新memeber表
            memberMapper.updateSign(accountId, continuous, today.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")), balance, member.getGrowth() + SIGN_GROWTH);
            return new SignResultVO(SIGN_POINTS, continuous, balance);
        } catch (Exception e) {
            redisTemplate.opsForValue().setBit(key, offset, false);
            throw e;
        }

    }

    @Override
    public MemberVO info() {
        long accountId = UserContext.requireAccountId();
        Member member = memberMapper.selectById(accountId);
        if (member == null) {
            throw new BusinessException(StatusCode.USER_NOT_FOUND);
        }

        MemberVO vo = new MemberVO();
        vo.setAccountId(member.getAccountId());
        vo.setPoints(member.getPoints());
        vo.setGrowth(member.getGrowth());
        vo.setLevel(member.getLevel());
        vo.setSignContinuous(member.getSignContinuous());

        // 最近签到处理
        LocalDate today = LocalDate.now();
        int offset = today.getDayOfMonth() - 1;
        String key = RedisKeys.Member.signBitmap(accountId, today.format(MONTH));
        Boolean bit = redisTemplate.opsForValue().getBit(key, offset);
        vo.setSignedToday(Boolean.TRUE.equals(bit));

        return vo;
    }

    @Override
    public PageResult<PointRecord> records(long page, long size) {
        long accountId = UserContext.requireAccountId();
        // 分页查询
        Page<PointRecord> pageParam = new Page<>(page, size);

        Page<PointRecord> result = pointRecordMapper.selectPage(pageParam, Wrappers.<PointRecord>lambdaQuery()
                .eq(PointRecord::getAccountId, accountId)
                .orderByDesc(PointRecord::getId));

        // 封装为统一PageResult
        return PageResult.of(result.getTotal(), page, result.getSize(), result.getRecords());
    }
}
